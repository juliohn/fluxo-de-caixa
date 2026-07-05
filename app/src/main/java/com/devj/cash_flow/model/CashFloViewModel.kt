package com.devj.cash_flow.model

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.devj.cash_flow.Entry

class CashFloViewModel : ViewModel() {

    companion object {
        private const val DATABASE_NAME = "cashflow.db"
        private const val TABLE_NAME = "cashflow"
    }

    private lateinit var database: SQLiteDatabase

    var type by mutableStateOf("RECEITA")
        private set
    var valueText by mutableStateOf("")
        private set
    var dateSelected by mutableStateOf("")
        private set
    var descriptionText by mutableStateOf("")
        private set

    val isFormValid: Boolean
        get() = valueText.isNotBlank() &&
                dateSelected.isNotBlank() &&
                descriptionText.isNotBlank()

    fun onTypeChange(newType: String) {
        type = newType
    }

    fun onValueChange(newValueText: String) {
        valueText = newValueText
    }

    fun onDateSelectedChange(newDateSelected: String) {
        dateSelected = newDateSelected
    }

    fun onDescriptionTextChange(newDescriptionText: String) {
        descriptionText = newDescriptionText
    }

    fun setupDatabase(context: Context) {
        database = SQLiteDatabase.openOrCreateDatabase(
            context.getDatabasePath(DATABASE_NAME),
            null
        )
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_NAME (
                _id INTEGER PRIMARY KEY AUTOINCREMENT,
                type TEXT,
                value TEXT,
                date TEXT,
                description TEXT
            )
            """.trimIndent()
        )
    }

    fun insertEntry() {
        val data = ContentValues().apply {
            put("type", type)
            put("value", valueText)
            put("date", dateSelected)
            put("description", descriptionText)
        }
        database.insert(TABLE_NAME, null, data)
        clearForm()
    }

    fun calculateCashBalance(entries: List<Entry>): Double {
        return entries.sumOf { entry ->
            val amount = entry.amount.replace(",", ".").toDoubleOrNull() ?: 0.0
            if (entry.type == "RECEITA") amount else -amount
        }
    }

    fun getAllEntries(): List<Entry> {
        val entries = mutableListOf<Entry>()
        val cursor = database.query(
            TABLE_NAME,
            arrayOf("type", "value", "date", "description"),
            null,
            null,
            null,
            null,
            "_id DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                entries.add(
                    Entry(
                        type = it.getString(0) ?: "",
                        amount = it.getString(1) ?: "",
                        date = it.getString(2) ?: "",
                        description = it.getString(3) ?: ""
                    )
                )
            }
        }
        return entries
    }

    fun clearForm() {
        type = "RECEITA"
        valueText = ""
        dateSelected = ""
        descriptionText = ""
    }
}
