package com.example.wywietlanieidnotatki;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import androidx.activity.EdgeToEdge;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private Button saveButton;
    private EditText idInput;
    private Button UpdateButton;
    private EditText UpdateInput;
    private Button DropButton;
    private EditText noteInput;
    private RecyclerView notesRecyclerView;
    private NoteAdapter adapter;
    private List<Note> noteList;
    private TextView emptyData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        emptyData = findViewById(R.id.EmptyData);
        dbHelper = new DatabaseHelper(this);
        saveButton = findViewById(R.id.saveButton);
        notesRecyclerView = findViewById(R.id.notesRecyclerView);
        idInput = findViewById(R.id.idInput);
        UpdateButton = findViewById(R.id.UpdateButton);
        UpdateInput = findViewById(R.id.UpdateInput);
        DropButton = findViewById(R.id.DropButton);
        dbHelper = new DatabaseHelper(this);
        noteInput = findViewById(R.id.noteInput);
        notesRecyclerView = findViewById(R.id.notesRecyclerView);
        noteList = new ArrayList<>();
        adapter = new NoteAdapter(noteList, id -> deleteNote(id));
        notesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        notesRecyclerView.setAdapter(adapter);

        notesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        notesRecyclerView.setAdapter(adapter);

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addNote();
            }
        });

        loadNotes();


        UpdateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                String idToUpdate = idInput.getText().toString();
                String UpdateNote = UpdateInput.getText().toString();
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COLUMN_NAME, UpdateNote);
                db.update(DatabaseHelper.TABLE_CONTACTS, values, DatabaseHelper.COLUMN_ID + " = ?", new String[]{idToUpdate});
                db.close();
                loadNotes();
            }
        });

        DropButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                String idToDelete = idInput.getText().toString();
                db.delete(DatabaseHelper.TABLE_CONTACTS, DatabaseHelper.COLUMN_ID + " = ?", new String[]{idToDelete});
                db.close();
                loadNotes();
            }
        });
    }

    private void deleteNote(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_CONTACTS, DatabaseHelper.COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        loadNotes(); // odśwież RecyclerView po usunięciu
    }


    private void addNote(){
        String NoteText = noteInput.getText().toString();
        if (NoteText.isEmpty()){
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NAME, NoteText);
//        values.put(DatabaseHelper.COLUMN_PHONE, contactText);

        db.insert(DatabaseHelper.TABLE_CONTACTS, null, values);
        db.close();

        noteInput.setText("");
        loadNotes();
    }

    private void loadNotes() {
        noteList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] projection = {DatabaseHelper.COLUMN_ID, DatabaseHelper.COLUMN_NAME};
        Cursor cursor = db.query(
                DatabaseHelper.TABLE_CONTACTS,
                projection,
                null, null, null, null,
                DatabaseHelper.COLUMN_ID + " DESC"
        );

        while (cursor.moveToNext()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
            String text = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
            noteList.add(new Note(id, text));
            Log.d("LOAD_NOTES", "Loaded note: " + text);
        }
        cursor.close();
        db.close();

        adapter.notifyDataSetChanged();

        if (noteList.isEmpty()) {
            notesRecyclerView.setVisibility(View.GONE);
            emptyData.setVisibility(View.VISIBLE);
        } else {
            notesRecyclerView.setVisibility(View.VISIBLE);
            emptyData.setVisibility(View.GONE);
        }

    }
}