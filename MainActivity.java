package com.nova.vector;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class MainActivity extends Activity {
    private static final int FONT_REQUEST = 41;
    private EditorView editor;
    private Typeface activeTypeface = Typeface.DEFAULT;
    private TextView fontStatus;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFFFCF5);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(12, 8, 12, 8);
        header.setBackgroundColor(0xFFFFFFFF);

        TextView title = new TextView(this);
        title.setText("NOVA VECTOR");
        title.setTextColor(0xFF282828);
        title.setTextSize(19);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));

        Button addText = makeButton("Add text");
        Button importFont = makeButton("Import font");
        header.addView(addText);
        header.addView(importFont);
        root.addView(header);

        editor = new EditorView(this);
        root.addView(editor, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setPadding(8, 6, 8, 6);
        footer.setBackgroundColor(0xFFFFFFFF);

        Button calligraphy = makeButton("Calligraphy");
        Button select = makeButton("Text mode");
        Button clear = makeButton("Clear");
        fontStatus = new TextView(this);
        fontStatus.setText("Default font");
        fontStatus.setTextColor(0xFF75684F);
        fontStatus.setTextSize(12);
        footer.addView(calligraphy);
        footer.addView(select);
        footer.addView(clear);
        footer.addView(fontStatus, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(footer);

        setContentView(root);

        addText.setOnClickListener(v -> showTextDialog());
        importFont.setOnClickListener(v -> launchFontPicker());
        calligraphy.setOnClickListener(v -> editor.setMode(EditorView.Mode.CALLIGRAPHY));
        select.setOnClickListener(v -> editor.setMode(EditorView.Mode.TEXT));
        clear.setOnClickListener(v -> editor.clear());
    }

    private Button makeButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        return button;
    }

    private void launchFontPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, FONT_REQUEST);
    }

    private void showTextDialog() {
        EditText field = new EditText(this);
        field.setHint("Type your lettering");
        new AlertDialog.Builder(this)
                .setTitle("Add editable text")
                .setView(field)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Add", (dialog, which) ->
                        editor.addText(field.getText().toString(), activeTypeface))
                .show();
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != FONT_REQUEST || resultCode != RESULT_OK || data == null) return;

        Uri uri = data.getData();
        if (uri == null) return;

        try {
            File destination = new File(getFilesDir(),
                    "font_" + System.currentTimeMillis() + ".font");
            try (InputStream input = getContentResolver().openInputStream(uri);
                 FileOutputStream output = new FileOutputStream(destination)) {
                if (input == null) throw new IllegalStateException("Unable to open selected font.");
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            }

            Typeface loaded = Typeface.createFromFile(destination);
            activeTypeface = loaded;
            editor.setTypeface(loaded);
            fontStatus.setText("Imported font active");
        } catch (Exception error) {
            new AlertDialog.Builder(this)
                    .setTitle("Font import failed")
                    .setMessage("Choose a valid Android-supported TTF or OTF font file.")
                    .setPositiveButton("OK", null)
                    .show();
        }
    }
}
