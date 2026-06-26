package com.incar.commerce.api

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import fi.iki.elonen.NanoHTTPD
import java.io.File
import java.io.FileOutputStream

class LocalTileServer(
    private val context: Context,
    port: Int = 8080
) : NanoHTTPD(port) {

    private var database: SQLiteDatabase? = null

    // Sao chép file mbtiles từ Assets ra bộ nhớ Cache của App để SQLite có thể đọc được
    fun startServer() {
        Thread {
            try {
                val dbFile = File(context.cacheDir, "vietnam.mbtiles")
                if (!dbFile.exists()) {
                    context.assets.open("vietnam.mbtiles").use { input ->
                        FileOutputStream(dbFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                }
                // Mở database dưới dạng Read-Only
                database = SQLiteDatabase.openDatabase(
                    dbFile.absolutePath, 
                    null, 
                    SQLiteDatabase.OPEN_READONLY or SQLiteDatabase.NO_LOCALIZED_COLLATORS
                )
                start(SOCKET_READ_TIMEOUT, false)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }

    fun stopServer() {
        stop()
        database?.close()
    }

    // Xử lý các yêu cầu HTTP từ MapLibre gửi lên
    override fun serve(session: IHTTPSession): Response {
        val uri = session.uri // Định dạng: /tiles/{z}/{x}/{y}.pbf hoặc /fonts/{fontstack}/{range}.pbf
        
        val parts = uri.split("/")
        if (parts.size >= 5 && parts[1] == "tiles") {
            val z = parts[2].toIntOrNull()
            val x = parts[3].toIntOrNull()
            val y = parts[4].replace(".pbf", "").replace(".vector.pbf", "").toIntOrNull()

            if (z != null && x != null && y != null) {
                val tileData = getTileBytes(z, x, y)
                if (tileData != null) {
                    val response = newFixedLengthResponse(
                        Response.Status.OK, 
                        "application/x-protobuf", 
                        tileData.inputStream(), 
                        tileData.size.toLong()
                    )
                    response.addHeader("Content-Encoding", "gzip")
                    return response
                }
            }
        } else if (parts.size >= 4 && parts[1] == "fonts") {
            val fontName = java.net.URLDecoder.decode(parts[2], "UTF-8")
            val rangeFile = parts[3]
            try {
                val assetPath = "fonts/$fontName/$rangeFile"
                val inputStream = context.assets.open(assetPath)
                return newFixedLengthResponse(
                    Response.Status.OK,
                    "application/x-protobuf",
                    inputStream,
                    inputStream.available().toLong()
                )
            } catch (e: Exception) {
                return newFixedLengthResponse(
                    Response.Status.NOT_FOUND,
                    MIME_PLAINTEXT,
                    "Font range not found: ${e.message}"
                )
            }
        } else if (parts.size >= 3 && parts[1] == "sprites") {
            val fileName = parts[2]
            try {
                val assetPath = "sprites/$fileName"
                val inputStream = context.assets.open(assetPath)
                val mimeType = if (fileName.endsWith(".png")) "image/png" else "application/json"
                return newFixedLengthResponse(
                    Response.Status.OK,
                    mimeType,
                    inputStream,
                    inputStream.available().toLong()
                )
            } catch (e: Exception) {
                return newFixedLengthResponse(
                    Response.Status.NOT_FOUND,
                    MIME_PLAINTEXT,
                    "Sprite file not found: ${e.message}"
                )
            }
        }
        return newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "Not found")
    }

    // Truy vấn dữ liệu nhị phân từ file SQLite .mbtiles
    private fun getTileBytes(z: Int, x: Int, y: Int): ByteArray? {
        if (database == null) return null
        
        // Chuyển đổi hệ tọa độ trục Y của Google Map sang TMS (được dùng trong MBTiles)
        val tmsY = (1 shl z) - 1 - y
        
        var bytes: ByteArray? = null
        val query = "SELECT tile_data FROM tiles WHERE zoom_level = ? AND tile_column = ? AND tile_row = ?"
        val cursor = database!!.rawQuery(query, arrayOf(z.toString(), x.toString(), tmsY.toString()))
        
        if (cursor.moveToFirst()) {
            bytes = cursor.getBlob(0)
        }
        cursor.close()
        return bytes
    }
}
