package id.ac.polbeng.afriza.sqliteexample

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteOpenHelper

class StudentDBHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    companion object {
        const val DATABASE_VERSION = 1
        const val DATABASE_NAME = "FeedReader.db"

        private const val SQL_CREATE_ENTRIES =
            "CREATE TABLE ${DBContract.UserEntry.TABLE_NAME} (" +
                    "${DBContract.UserEntry.COLUMN_NIM} TEXT PRIMARY KEY," +
                    "${DBContract.UserEntry.COLUMN_NAME} TEXT," +
                    "${DBContract.UserEntry.COLUMN_AGE} TEXT)"

        private const val SQL_DELETE_ENTRIES =
            "DROP TABLE IF EXISTS ${DBContract.UserEntry.TABLE_NAME}"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(SQL_CREATE_ENTRIES)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL(SQL_DELETE_ENTRIES)
        onCreate(db)
    }

    override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onUpgrade(db, oldVersion, newVersion)
    }


    @Throws(SQLiteConstraintException::class)
    fun createStudent(student: StudentModel): Long {
        val db = writableDatabase
        val values = ContentValues()

        values.put(DBContract.UserEntry.COLUMN_NIM, student.nim)
        values.put(DBContract.UserEntry.COLUMN_NAME, student.name)
        values.put(DBContract.UserEntry.COLUMN_AGE, student.age)

        return db.insert(DBContract.UserEntry.TABLE_NAME, null, values)
    }


    fun searchStudentByNIM(nim: String): ArrayList<StudentModel> {
        val students = ArrayList<StudentModel>()
        val db = readableDatabase

        val query = "SELECT * FROM ${DBContract.UserEntry.TABLE_NAME} WHERE ${DBContract.UserEntry.COLUMN_NIM} = ?"
        val cursor = db.rawQuery(query, arrayOf(nim))

        if (cursor.moveToFirst()) {
            val name = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_NAME))
            val age = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_AGE))

            students.add(StudentModel(nim, name, age))
        }

        cursor.close()
        return students
    }


    fun searchStudentByName(nameInput: String): ArrayList<StudentModel> {
        val students = ArrayList<StudentModel>()
        val db = readableDatabase

        val query = "SELECT * FROM ${DBContract.UserEntry.TABLE_NAME} WHERE ${DBContract.UserEntry.COLUMN_NAME} LIKE ?"
        val cursor = db.rawQuery(query, arrayOf("%$nameInput%"))

        while (cursor.moveToNext()) {
            val nim = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_NIM))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_NAME))
            val age = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_AGE))

            students.add(StudentModel(nim, name, age))
        }

        cursor.close()
        return students
    }


    fun readStudents(): ArrayList<StudentModel> {
        val students = ArrayList<StudentModel>()
        val db = readableDatabase

        val query = "SELECT * FROM ${DBContract.UserEntry.TABLE_NAME} ORDER BY ${DBContract.UserEntry.COLUMN_NIM}"
        val cursor = db.rawQuery(query, null)

        while (cursor.moveToNext()) {
            val nim = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_NIM))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_NAME))
            val age = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_AGE))

            students.add(StudentModel(nim, name, age))
        }

        cursor.close()
        return students
    }


    fun updateStudent(student: StudentModel): Int {
        val db = writableDatabase

        val values = ContentValues()
        values.put(DBContract.UserEntry.COLUMN_NAME, student.name)
        values.put(DBContract.UserEntry.COLUMN_AGE, student.age)

        val selection = "${DBContract.UserEntry.COLUMN_NIM} = ?"
        val selectionArgs = arrayOf(student.nim)

        return db.update(DBContract.UserEntry.TABLE_NAME, values, selection, selectionArgs)
    }


    fun deleteStudent(nim: String): Int {
        val db = writableDatabase

        val selection = "${DBContract.UserEntry.COLUMN_NIM} = ?"
        val selectionArgs = arrayOf(nim)

        return db.delete(DBContract.UserEntry.TABLE_NAME, selection, selectionArgs)
    }
}
