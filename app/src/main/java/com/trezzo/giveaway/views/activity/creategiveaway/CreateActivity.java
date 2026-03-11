package com.trezzo.giveaway.views.activity.creategiveaway;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.adapter.AdapterGiveaway7;
import com.trezzo.giveaway.controllers.APICreateGiveaway;
import com.trezzo.giveaway.controllers.APIGiveAwayType7;
import com.trezzo.giveaway.controllers.APIRegister;
import com.trezzo.giveaway.databinding.ActivityCreateBinding;
import com.trezzo.giveaway.databinding.ActivityRegisterBinding;
import com.trezzo.giveaway.repository.RepoGiveawayContest;
import com.trezzo.giveaway.views.activity.MainActivity;
import com.trezzo.giveaway.views.activity.detailpage.DetailActivity;

import org.spongycastle.jce.provider.BouncyCastleProvider;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.SecureRandom;
import java.security.Security;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CreateActivity extends AppCompatActivity implements AdapterView.OnItemSelectedListener{

    private ActivityCreateBinding binding;

    private ActivityResultLauncher<String[]> pickPdfLauncher;

    private String[] userLanguage = {
            "Hindi", "English",
            "Bengali", "Tamil",
            "Telugu","Marathi","Gujarati",
            "Kannada","Malayalam","Punjabi","Assamese","Manipuri"
    };

    boolean[] selectedLanguages = new boolean[userLanguage.length];
    ArrayList<Integer> langList = new ArrayList<>();



    private String[] channelCategory = {
            "Channel Type","Youtube", "Instagram"
    };

    Animation slideDown;

    String saveduserID;

    String pdfFileBase64,pdfFileBase642;

     String userPassword, winningNumber;

    //CREATE PDF
    private ActivityResultLauncher<String> requestPermissionLauncher;
    private static final String LOWER      = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS     = "0123456789";
    private static final String SYMBOLS    = "&*#"; // use whatever symbols you want
    // Combined pool (lowercase + digits + symbols)
    private static final String ALL = LOWER + DIGITS + SYMBOLS;

    private final SecureRandom random = new SecureRandom();

    private Long selectedDateMillis = null;
    private Integer selectedHour = null;
    private Integer selectedMinute = null;

    private  int languageValue = 50;

    String finalText2;

    APIGiveAwayType7 apiGiveAwayType7;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityCreateBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        // ********* SHARED PREFERENCE *********
        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPref.getString("userid", "");
        //savedinviteCode = sharedPref.getString("inviteCode", "");


        //CREATE PDF
        // add only if not already present
        if (Security.getProvider("SC") == null) {
            Security.addProvider(new BouncyCastleProvider());
        }

        // Setup permission launcher
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                new ActivityResultCallback<Boolean>() {
                    @Override
                    public void onActivityResult(Boolean isGranted) {
                        if (Boolean.TRUE.equals(isGranted)) {
                            createPdfFlow();
                        } else {
                            Toast.makeText(CreateActivity.this, "Permission denied", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );


        // Take the instance of Spinner and apply OnItemSelectedListener on it

        /*ANIMATION*/
        slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);


        binding.languagespinner.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                showLanguageDialog();
            }
            return true; // prevents default spinner dropdown
        });

        binding.languagespinner.setAdapter(
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item,
                        new String[]{"Choose language"})
        );


//        binding.languagespinner.setPrompt("Choose language");
//        binding.languagespinner.setOnItemSelectedListener(this);
//
//        // Create the instance of ArrayAdapter having the list of courses
//        ArrayAdapter<String> ad = new ArrayAdapter<>(
//                this,
//                android.R.layout.simple_spinner_item,
//                userLanguage
//        );
//
//        // Set simple layout resource file for each item of spinner
//        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//
//        // Set the ArrayAdapter (ad) data on the Spinner which binds data to spinner
//        binding.languagespinner.setAdapter(ad);


        binding.editDate.setOnClickListener(v -> {
            MaterialDatePicker<Long> datePicker =
                    MaterialDatePicker.Builder.datePicker()
                            .setTitleText("Select Date")
                            .build();

            datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
           // save selected date

            datePicker.addOnPositiveButtonClickListener(selection -> {
                selectedDateMillis = selection;
                Calendar calendar = Calendar.getInstance();
                calendar.setTimeInMillis(selection);

                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
                binding.editDate.setText(sdf.format(calendar.getTime()));

                validateDateTimeIfReady();

            });
        });

        binding.editTime.setOnClickListener(v -> {

            MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
                    .setTitleText("Select Time")
                    .setTimeFormat(TimeFormat.CLOCK_24H) // or TimeFormat.CLOCK_24H
                    .build();

            timePicker.show(getSupportFragmentManager(), "TIME_PICKER");

            timePicker.addOnPositiveButtonClickListener(dialog -> {

                int hour = timePicker.getHour();
                int minute = timePicker.getMinute();

                selectedHour = timePicker.getHour();
                selectedMinute = timePicker.getMinute();

                // Convert to desired format
                Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.HOUR_OF_DAY, hour);
                calendar.set(Calendar.MINUTE, minute);

                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
                binding.editTime.setText(sdf.format(calendar.getTime()));


                validateDateTimeIfReady();

            });
        });


        binding.editName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputName.setError(null);
                binding.textInputName.setErrorEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.editDate.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputDate.setError(null);
                binding.textInputDate.setErrorEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.editTime.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputTime.setError(null);
                binding.textInputTime.setErrorEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.editPrize.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputPrize.setError(null);
                binding.textInputPrize.setErrorEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.editTitle.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputTitle.setError(null);
                binding.textInputTitle.setErrorEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.editChannellink.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputChannelLink.setError(null);
                binding.textInputChannelLink.setErrorEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });



        binding.channelType.setPrompt("Channel Type");
        binding.channelType.setOnItemSelectedListener(this);

        ArrayAdapter<String> channelAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                channelCategory
        );

        channelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.channelType.setAdapter(channelAdapter);


        pickPdfLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {
                        handlePdfUri(uri);
                    }
                }
        );

        binding.btnAddpdf.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //pickPdfLauncher.launch(new String[]{"application/pdf"});
                binding.progressPdf.setVisibility(View.VISIBLE);
                binding.btnAddpdf.setVisibility(View.GONE);


                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    createPdfFlow();
                } else {
                    if (ContextCompat.checkSelfPermission(CreateActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            != PackageManager.PERMISSION_GRANTED) {
                        if (shouldShowRequestPermissionRationale(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                            Toast.makeText(CreateActivity.this, "Storage permission is required to save the PDF", Toast.LENGTH_LONG).show();
                        }
                        requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
                    } else {
                        createPdfFlow();
                    }
                }


            }
        });


        binding.btnCreategiveawy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String userName = binding.editName.getText().toString();
                String endDate = binding.editDate.getText().toString();
                String endTime = binding.editTime.getText().toString();
                String prizeAmount = binding.editPrize.getText().toString();
                //String value = binding.languagespinner.getSelectedItem().toString();
                int languageSpinner =languageValue;
                int channelType = binding.channelType.getSelectedItemPosition();
                String giveawayTitle = binding.editTitle.getText().toString().trim();
                String channelLink = binding.editChannellink.getText().toString();

                String pdfName = binding.pdfName.getText().toString();
                String pdfFile = pdfFileBase64;

                if (userName.isEmpty()) {
                    binding.textInputName.setError("Giveaway name is required");
                    binding.textInputName.requestFocus();

                } else if (endDate.isEmpty()) {
                    binding.textInputDate.setError("EndDate is required");
                    binding.textInputDate.requestFocus();
                }

                else if (endTime.isEmpty()) {
                    binding.textInputTime.setError("EndTime is required");
                    binding.textInputTime.requestFocus();
                }

                else if (prizeAmount.isEmpty()) {
                    binding.textInputPrize.setError("Prize amount is required");
                    binding.textInputPrize.requestFocus();
                }

                else if (languageSpinner == 50) {
                    showErrorMessage("Please select a language");
                   // Toast.makeText(getApplicationContext(), "Please select a language", Toast.LENGTH_SHORT).show();
                }

                else if (channelType == 0) {
                    showErrorMessage("Please select a channel type");
                   // Toast.makeText(getApplicationContext(), "Please select a channel type", Toast.LENGTH_SHORT).show();
                }

                else if (giveawayTitle.length() < 2 || giveawayTitle.length() > 15) {
                    binding.textInputTitle.setError("Prize Name min 2 to 15");
                    binding.textInputTitle.requestFocus();
                }

                else if (channelLink.isEmpty()) {
                    binding.textInputChannelLink.setError("Channel link is required");
                    binding.textInputChannelLink.requestFocus();
                }

                else if (pdfName.isEmpty()) {

                    showErrorMessage("Please generate PDF");
                }

                else {
                    // All fields valid

                    APICreateGiveaway callSignupBlockApi = new APICreateGiveaway();
                    callSignupBlockApi.getCreateGiveaway(saveduserID,userName,binding.editDate.getText().toString()+" "+binding.editTime.getText().toString(),finalText2,prizeAmount,String.valueOf(channelType),channelLink,winningNumber,userPassword,pdfFileBase64,"1",binding.editTitle.getText().toString(),"","","","",new APICreateGiveaway.AuthResponseCallback() {

                        @Override
                        public void onResponse(String responseCode) {


                            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                            startActivity(intent);
                            finish();


                        }

                        @Override
                        public void onError(String responseCode) {
                            binding.progressLoading.setVisibility(View.GONE);
                            binding.btnCreategiveawy.setVisibility(View.VISIBLE);

                                showErrorMessage(getString(R.string.error_api));


                        }

                    });

                }



            }
        });

    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {

    }

    private void showErrorMessage(String content) {

        binding.alertError.errorNotify.setAnimation(slideDown);
        binding.alertError.errorNotify.setVisibility(View.VISIBLE);
        binding.alertError.errorMessage.setText(content);
        binding.alertError.errorNotify.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(),R.color.apptheme));
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                binding.alertError.errorNotify.setVisibility(View.GONE);
            }
        }, 4000);
    }



    private void handlePdfUri(Uri uri) {
        try {

            String pdfFileName = getFileNameFromUri(uri);   // ← GET FILE NAME
            binding.pdfName.setText(pdfFileName);

            InputStream is = getContentResolver().openInputStream(uri);
            byte[] pdfBytes = readAllBytes(is);


            // Convert to Base64
          //  pdfFileBase64 = Base64.encodeToString(pdfBytes, Base64.DEFAULT);

            // TODO: save or upload your Base64 string
            //   Log.d("BASE64_PDF", base64String);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getFileNameFromUri(Uri uri) {
        String fileName = null;

        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        fileName = cursor.getString(nameIndex);
                    }
                }
            } finally {
                cursor.close();
            }
        }

        // Fallback if cursor failed (e.g., for "file://" URIs)
        if (fileName == null) {
            fileName = uri.getLastPathSegment();
        }

        return fileName;
    }


    private byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[4096];
        while ((nRead = is.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return buffer.toByteArray();
    }






    //CREATE PDF
    private void createPdfFlow() {

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String time = new SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                            .format(new Date());
                    String name = binding.editName.getText().toString()+"_" +binding.editDate.getText().toString()+"_" +time+ ".pdf";

                    Bitmap logoBitmap = drawableToBitmap(R.drawable.trextxt);

                    // 1️⃣ Create and save PDF → get Uri
                    Uri savedUri = createPdfWithCenteredLogo(CreateActivity.this, name, logoBitmap);

                    // 2️⃣ Convert saved PDF to Base64
                    pdfFileBase64 = null;
                    if (savedUri != null) {
                        pdfFileBase64 = getBase64FromUri(savedUri);  // ← HERE!
                    }

                    final Uri finalUri = savedUri;
                    pdfFileBase642= pdfFileBase64;



                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            binding.progressPdf.setVisibility(View.GONE);
                            binding.btnAddpdf.setVisibility(View.VISIBLE);

                            if (finalUri != null) {
                               // Toast.makeText(CreateActivity.this, "PDF saved", Toast.LENGTH_LONG).show();
                                String pdfFileName = getFileNameFromUri(savedUri);   // ← GET FILE NAME
                                binding.pdfName.setText(pdfFileName);
                                // 3️⃣ Use Base64
                                if (pdfFileBase642 != null) {
                                    Log.d("PDF_BASE64", pdfFileBase642);
                                    // sendToServer(finalBase64);
                                    // copyToClipboard(finalBase64);
                                    // storeInDatabase(finalBase64);
                                }

                               // openPdf(CreateActivity.this, finalUri);
                            } else {
                                Toast.makeText(CreateActivity.this, "PDF creation failed", Toast.LENGTH_LONG).show();
                            }
                        }
                    });

                } catch (final Exception e) {

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            binding.progressPdf.setVisibility(View.GONE);
                            binding.btnAddpdf.setVisibility(View.VISIBLE);
                            createPdfFlow();
                           // Toast.makeText(CreateActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        }).start();
    }

    /**
     * Convert any drawable resource (bitmap or vector) into a Bitmap.
     * Returns null on failure.
     */
    private Bitmap drawableToBitmap(int drawableResId) {
        try {
            Drawable drawable = ContextCompat.getDrawable(this, drawableResId);
            if (drawable == null) {
                //Log.e(TAG, "drawableToBitmap: drawable is null for resId=" + drawableResId);
                return null;
            }

            if (drawable instanceof BitmapDrawable) {
                BitmapDrawable bd = (BitmapDrawable) drawable;
                if (bd.getBitmap() != null) return bd.getBitmap();
            }

            int width = drawable.getIntrinsicWidth() > 0 ? drawable.getIntrinsicWidth() : 800;
            int height = drawable.getIntrinsicHeight() > 0 ? drawable.getIntrinsicHeight() : 300;

            // Protect from too large sizes
            final int MAX_DIM = 3000;
            if (width > MAX_DIM) {
                float ratio = (float) MAX_DIM / width;
                width = MAX_DIM;
                height = (int) (height * ratio);
            }
            if (height > MAX_DIM) {
                float ratio = (float) MAX_DIM / height;
                height = MAX_DIM;
                width = (int) (width * ratio);
            }

            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
            drawable.draw(canvas);
            return bitmap;
        } catch (Exception e) {
           // Log.e(TAG, "drawableToBitmap: exception", e);
            return null;
        }
    }

    /**
     * Creates PDF with centered logo at the top (no header table).
     * Returns Uri to the saved PDF or null on failure.
     */
    private Uri createPdfWithCenteredLogo(Context context, String filename, Bitmap logoBitmap) throws Exception {
        Document document = new Document();

        OutputStream out = null;
        Uri targetUri = null;
        File outFile = null;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, filename);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/");
            targetUri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (targetUri == null) throw new Exception("Unable to create file in MediaStore");
            out = context.getContentResolver().openOutputStream(targetUri);
        } else {
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!downloadsDir.exists()) {
                boolean ok = downloadsDir.mkdirs();
                if (!ok) throw new Exception("Could not create downloads directory");
            }
            outFile = new File(downloadsDir, filename);
            out = new FileOutputStream(outFile);
        }


        // Keep reference to writer so we can draw on the page
        PdfWriter writer = PdfWriter.getInstance(document, out);

        // ---------- ADD: Encryption BEFORE opening the document ----------
        String pwd = generatePassword(32);
        String pwd2 = generateNumericPassword(4);
        winningNumber = pwd2;
         userPassword  = pwd;                       // password required to open
        final String ownerPassword = pwd;   // should be strong & different

//        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
//        ClipData clip = ClipData.newPlainText("Password", userPassword);
//        clipboard.setPrimaryClip(clip);


        try {
            // Try AES-256 first
            writer.setEncryption(
                    userPassword.getBytes("UTF-8"),
                    ownerPassword.getBytes("UTF-8"),
                    PdfWriter.ALLOW_PRINTING,        // set permissions as needed
                    PdfWriter.ENCRYPTION_AES_256
            );
        } catch (Exception e256) {
            // Fallback to AES-128 (more compatible on Android without extra providers)
          //  Log.w(TAG, "AES-256 not available, falling back to AES-128", e256);
            writer.setEncryption(
                    userPassword.getBytes("UTF-8"),
                    ownerPassword.getBytes("UTF-8"),
                    PdfWriter.ALLOW_PRINTING,
                    PdfWriter.ENCRYPTION_AES_128
            );
        }
        // -----------------------------------------------------------------
        document.open();


        // Add centered logo if available
        if (logoBitmap != null) {
            try {
                byte[] logoBytes = bitmapToByteArray(logoBitmap);
                Image logo = Image.getInstance(logoBytes);

                // exact size you provided (in points)
                logo.scaleAbsolute(138f, 37f);
                logo.setAlignment(Element.ALIGN_CENTER);

                // Add a little top margin (empty paragraph)
                document.add(new Paragraph("\n"));
                document.add(logo);
                document.add(new Paragraph("\n"));
            } catch (Exception e) {
                //Log.e(TAG, "Failed adding logo to PDF", e);
                // continue without logo
            }
        } else {
           // Log.w(TAG, "createPdfWithCenteredLogo: logoBitmap is null, skipping logo");
        }

        // ---- Title (left) and Date (right) on the same line ----
        Font bodyTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        String date = sdf.format(new Date());

        // Create a 2-column table, full width
        PdfPTable titleDateTable = new PdfPTable(2);
        titleDateTable.setWidthPercentage(100f);
        titleDateTable.setWidths(new float[]{3f, 1f}); // left column wider than right

        // Left cell: Title
        PdfPCell titleCell = new PdfPCell(new Paragraph("Hi Participants,", bodyTitle));
        titleCell.setBorder(PdfPCell.NO_BORDER);
        titleCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        titleCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        // Right cell: Date


        // Add cells to table
        titleDateTable.addCell(titleCell);


        // Add a top margin of ~20 dp/pt
        titleDateTable.setSpacingBefore(50f);

        // Add table to document
        document.add(titleDateTable);

        // Optional spacing after
        document.add(new Paragraph("\n"));

        // ---- Content after Title & Date ----
        //  Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

        // Normal and bold fonts
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);
        Font boldFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);

// Create a paragraph and add different styled Chunks
        Paragraph announcementHeading = new Paragraph();
        announcementHeading.add(new Chunk("We’re excited to announce the results for ", normalFont));
        announcementHeading.add(new Chunk(binding.editName.getText().toString(), boldFont)); // Title bold
        announcementHeading.add(new Chunk(" conducted on ", normalFont));
        announcementHeading.add(new Chunk(binding.editDate.getText().toString(), boldFont)); // Start date bold
        announcementHeading.add(new Chunk(", Check your winning code below:", normalFont));


// Main announcement heading
//        Paragraph announcementHeading = new Paragraph(
//                "We’re excited to announce the results for "+titleGV.getText().toString() +" conducted on "+startDateGV.getText().toString()+ " , Check your winning code below:",
//                normalFont
//        );
        announcementHeading.setAlignment(Element.ALIGN_LEFT);
        announcementHeading.setSpacingAfter(10f);  // space after heading

//// Subtext / instructions
//        Paragraph subText = new Paragraph(
//                "Check your winning code below:",
//                normalFont
//        );
//        subText.setAlignment(Element.ALIGN_LEFT);
//        subText.setSpacingAfter(20f); // more gap before the next section
//
//// Add the new content to the document
        document.add(announcementHeading);
        //  document.add(subText);

// -------------------------
// Winning Code title + OTP 5-digit block (centered)
// -------------------------

// --- Winning Code Section ---

// Use static code instead of random
        String otp = "12345";

// Winning title
        Font winningTitleFont = getCustomFont(context, R.font.digb, 30f, Font.NORMAL, BaseColor.BLACK);
        //  Font bodyTitle = getCustomFont(context, R.font.digib, 20f, Font.BOLD, BaseColor.BLACK);

        Paragraph winningTitle = new Paragraph("Winning Number", winningTitleFont);
        winningTitle.setAlignment(Element.ALIGN_CENTER);
        winningTitle.setSpacingBefore(80f);
        winningTitle.setSpacingAfter(10f);
        document.add(winningTitle);

// small spacing
        document.add(new Paragraph("\n"));

// OTP boxes table (5 columns + 4 spacers)
        PdfPTable otpTable = new PdfPTable(otp.length() * 2 - 1); // digits + spacers
        otpTable.setWidthPercentage(80f);
        otpTable.setSpacingBefore(6f);
        otpTable.setHorizontalAlignment(Element.ALIGN_CENTER);

// Calculate widths: digit box 1f, spacer 0.2f
        float[] widths = new float[otp.length() * 2 - 1];
        for (int i = 0; i < widths.length; i++) {
            widths[i] = (i % 2 == 0) ? 1f : 0.2f; // digit, spacer, digit, spacer...
        }
        otpTable.setWidths(widths);

// Styling
        //  Font otpFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 25, BaseColor.WHITE);
        Font otpFont = getCustomFont(context, R.font.digb, 30f, Font.NORMAL, BaseColor.WHITE);
        BaseColor otpBoxBg = BaseColor.BLACK;

        for (int i = 0; i < otp.length(); i++) {
            // Digit cell
            PdfPCell dCell = new PdfPCell(new Paragraph(String.valueOf(otp.charAt(i)), otpFont));
            dCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            dCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            dCell.setFixedHeight(70f);
            dCell.setBackgroundColor(otpBoxBg);
            dCell.setBorder(PdfPCell.NO_BORDER);
            otpTable.addCell(dCell);

            // Spacer cell — skip after last digit
            if (i < otp.length() - 1) {
                PdfPCell spacer = new PdfPCell(new Paragraph(""));
                spacer.setBorder(PdfPCell.NO_BORDER);
                otpTable.addCell(spacer);
            }
        }
        document.add(otpTable);
// optional caption under the OTP
        Font captionFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.DARK_GRAY);
        Paragraph caption = new Paragraph("", captionFont);
        caption.setAlignment(Element.ALIGN_CENTER);
        caption.setSpacingBefore(6f);
        document.add(caption);

// extra spacing after
        document.add(new Paragraph("\n\n"));


        // -------------------------
        // Add bottom info box (rounded purple rectangle with white text)
        // -------------------------
        try {
            PdfContentByte cb = writer.getDirectContent();

            // Page dimensions and margins
            float pageWidth = document.getPageSize().getWidth();
            float left = document.leftMargin() + 0f;   // left inset
            float right = pageWidth - document.rightMargin() - 0f;
            float boxWidth = right - left;

            // Box height (adjust as needed) and bottom offset
            float boxHeight = 110f; // in points; tweak to fit content
            float bottomOffset = document.bottomMargin() + 20f; // distance from bottom of page

            // Coordinates for rectangle (lower-left corner)
            float llx = left;
            float lly = bottomOffset;
            float ury = lly + boxHeight;

            // Draw rounded rectangle (background)
            BaseColor purple = new BaseColor(0xF0, 0xF0, 0xF0); // adjust RGB if needed
            cb.saveState();
            cb.setColorFill(purple);
            float cornerRadius = 6f;
            cb.roundRectangle(llx, lly, boxWidth, boxHeight, cornerRadius);
            cb.fill();
            cb.restoreState();

            // Create a PdfPTable to hold the white text inside the box
            PdfPTable boxTable = new PdfPTable(1);
            boxTable.setTotalWidth(boxWidth - 24f); // inner padding (left+right)
            boxTable.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
            boxTable.getDefaultCell().setPadding(0f);
            boxTable.getDefaultCell().setPaddingLeft(12f);
            boxTable.getDefaultCell().setPaddingRight(12f);
            boxTable.getDefaultCell().setPaddingTop(12f);
            boxTable.getDefaultCell().setPaddingBottom(12f);

            // Fonts (white)
            Font heading = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.BLACK);
            Font body = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);

            // Add heading / paragraphs (replace these strings with your content)
            Paragraph p1 = new Paragraph("Thank You for Participating!", heading);
            p1.setSpacingAfter(6f);
            Paragraph p2 = new Paragraph("Big congratulations to all our winners — enjoy your exciting prizes!", body);
            p2.setSpacingAfter(6f);
            Paragraph p3 = new Paragraph("For those who didn't win this time, don't be disheartened. Every giveaway is a fresh chance, and your next big win might be just around the corner.", body);
            p3.setSpacingAfter(6f);

            // Add as a single cell so wrapping and spacing work
            PdfPCell c = new PdfPCell();
            c.setBorder(PdfPCell.NO_BORDER);
            c.setVerticalAlignment(Element.ALIGN_TOP);
            c.setPadding(0);
            c.addElement(p1);
            c.addElement(p2);
            c.addElement(p3);


            boxTable.addCell(c);

            // Calculate Y coordinate where table's top should be placed.
            // writeSelectedRows expects coordinates of the *top* of the table.
            float tableTopY = lly + boxHeight - 8f; // small top padding inside box
            float tableLeftX = llx + 12f;           // left padding inside box

            // Write table at absolute position (x, y-from-bottom)
            boxTable.writeSelectedRows(0, -1, tableLeftX, tableTopY, cb);

        } catch (Exception e) {
           // Log.e(TAG, "Failed to draw bottom info box", e);
            // continue without box
        }

        // Finish
        document.close();
        if (out != null) out.close();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return targetUri;
        } else {
            if (outFile != null && outFile.exists()) {
                return FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", outFile);
            } else {
                return null;
            }
        }
    }

    // Open PDF using intent
    private void openPdf(Context context, Uri uri) {
        try {

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");

            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            context.startActivity(Intent.createChooser(intent, "Open PDF with"));
        } catch (Exception e) {
            //Log.e(TAG, "openPdf: no app found", e);
            Toast.makeText(context, "No application found to open PDF", Toast.LENGTH_LONG).show();
        }
    }

    // Helper: convert Bitmap to byte[] (PNG)
    private byte[] bitmapToByteArray(Bitmap bitmap) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        boolean ok = bitmap.compress(Bitmap.CompressFormat.PNG, 100, bos);
        if (!ok) {
            throw new Exception("Failed to compress bitmap");
        }
        return bos.toByteArray();
    }

    // Helper: load TTF from res/font into BaseFont
    private Font getCustomFont(Context context, int resId, float size, int style, BaseColor color) throws Exception {
        // Read the font file into a byte array
        InputStream is = context.getResources().openRawResource(resId);
        byte[] buffer = new byte[is.available()];
        is.read(buffer);
        is.close();

        // Create BaseFont from the byte array
        BaseFont bf = BaseFont.createFont(
                "digb.ttf",               // arbitrary name
                BaseFont.IDENTITY_H,       // support Unicode
                BaseFont.EMBEDDED,
                true,
                buffer,
                null
        );

        return new Font(bf, size, style, color);
    }

    private String generatePassword(int length) {
        if (length <= 0) return "";

        // Ensure at least one digit and one symbol included
        List<Character> chars = new ArrayList<>(length);

        // Add one digit
        chars.add(randomCharFrom(DIGITS));
        // Add one symbol
        chars.add(randomCharFrom(SYMBOLS));
        // Fill the remaining with random chars from ALL
        for (int i = 2; i < length; i++) {
            chars.add(randomCharFrom(ALL));
        }

        // Shuffle to avoid predictable placement of digit/symbol
        Collections.shuffle(chars, random);

        // Build string
        StringBuilder sb = new StringBuilder(length);
        for (char c : chars) sb.append(c);
        return sb.toString();
    }

    private String generateNumericPassword(int length) {
        if (length <= 0) return "";

        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(DIGITS.charAt(random.nextInt(DIGITS.length())));
        }
        return sb.toString();
    }

    private char randomCharFrom(String pool) {
        int idx = random.nextInt(pool.length());
        return pool.charAt(idx);
    }




    private String getBase64FromUri(Uri uri) throws Exception {
        InputStream is = getContentResolver().openInputStream(uri);
        byte[] pdfBytes = readAllBytes(is);
        is.close();
        return Base64.encodeToString(pdfBytes, Base64.NO_WRAP);
    }


    private void showLanguageDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose Languages");

        builder.setMultiChoiceItems(userLanguage, selectedLanguages, (dialog, which, isChecked) -> {
            if (isChecked) {
                if (!langList.contains(which)) {
                    langList.add(which);
                }
            } else {
                langList.remove(Integer.valueOf(which));
            }
        });

        builder.setPositiveButton("OK", (dialog, which) -> {
            StringBuilder sb = new StringBuilder();
            StringBuilder sb2 = new StringBuilder();

            for (int pos : langList) {
                Log.d("SelectedPos", "User selected index: " + pos);

                languageValue = pos;

            }

            for (int i = 0; i < langList.size(); i++) {
                int pos = langList.get(i);
                sb2.append(pos);
                sb.append(userLanguage[langList.get(i)]);
                if (i != langList.size() - 1) sb.append(", ");
                if (i != langList.size() - 1)
                    sb2.append(",");
            }

            finalText2 = sb.length() == 0 ? "Choose language" : sb2.toString();
            // If nothing selected → show hint again
            String finalText = sb.length() == 0 ? "Choose language" : sb.toString();

            if(finalText.equals("Choose language")){
                languageValue = 50;
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_spinner_item,
                    new String[]{finalText}
            );
            binding.languagespinner.setAdapter(adapter);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }


    private void validateDateTimeIfReady() {
        // Only validate when both date and time are selected
        if (selectedDateMillis == null || selectedHour == null || selectedMinute == null) {
            return;
        }

        // Build full DateTime from picked date + time
        Calendar selectedCal = Calendar.getInstance();
        selectedCal.setTimeInMillis(selectedDateMillis);
        selectedCal.set(Calendar.HOUR_OF_DAY, selectedHour);
        selectedCal.set(Calendar.MINUTE, selectedMinute);
        selectedCal.set(Calendar.SECOND, 0);
        selectedCal.set(Calendar.MILLISECOND, 0);

        long now = System.currentTimeMillis();
        long selectedMillis = selectedCal.getTimeInMillis();

        // Condition A: selected time must be >= current time
        if (selectedMillis < now) {
            showErrorMessage("Selected date & time cannot be in the past!");
            binding.editDate.setText("");
            binding.editTime.setText("");
            return;
        }

        // Condition B: selected time must be within 3 days
        long maxAllowed = now + (3L * 24 * 60 * 60 * 1000); // now + 3 days

        if (selectedMillis > maxAllowed) {
            showErrorMessage("Date & time must be within 3 days from now!");
            binding.editDate.setText("");
            binding.editTime.setText("");
            return;
        }

        // If both conditions pass → valid
        // Toast.makeText(this, "Date & time is valid!", Toast.LENGTH_SHORT).show();
    }


    @Override
    protected void onResume() {
        super.onResume();

      //  CallApiGiveAwayType15();

    }

//    private void CallApiGiveAwayType15() {
//
//        apiGiveAwayType7 = new APIGiveAwayType7();
//        apiGiveAwayType7.getapigiveawayType7(saveduserID,new APIGiveAwayType7.AuthResponseCallback() {
//
//            @Override
//            public void onSuccess(List<RepoGiveawayContest> modifiedList) {
//                //binding.specialTitle.setVisibility(View.VISIBLE);
//                AdapterGiveaway7 adapterGiveaway7 = new AdapterGiveaway7(getApplicationContext(),modifiedList);
//                adapterGiveaway7.setOnItemClickListener((position, item) -> {
//
//
//                    if(item.getContestStatus().equals("live")){
//
//                        Intent intent = new Intent(CreateActivity.this, DetailActivity.class);
//                        intent.putExtra("giveawayId", item.getGiveawayId());
//                        intent.putExtra("giveawayName", item.getGiveawayName());
//                        intent.putExtra("giveawayType", item.getGiveawayType());
//                        intent.putExtra("giveawayPdf", item.getGiveawayPdf());
//                        intent.putExtra("giveawayStartDate", item.getGiveawayStartdate());
//                        intent.putExtra("giveawayServerDate", item.getGiveawayServerdate());
//                        intent.putExtra("giveawayEndDate", item.getGiveawayEnddate());
//                        intent.putExtra("giveawayWinType", item.getWinType());
//                        intent.putExtra("giveawayWinHint", item.getWinHint());
//                        intent.putExtra("winInviter", item.getWinInviter());
//
//                        intent.putExtra("team1Name", item.getTeamName1());
//                        intent.putExtra("team2Name", item.getTeamName2());
//                        intent.putExtra("team1Image", item.getTeamImage1());
//                        intent.putExtra("team2Image", item.getTeamImage2());
//                        intent.putExtra("joinedCount", item.getTotalJoined());
//
//                        intent.putExtra("contestTypeNine", item.getContestTypeNine());
//
//                        intent.putExtra("pageTitle", item.getPageTitle());
//                        intent.putExtra("pageImage", item.getPageImage());
//                        intent.putExtra("pageLink", item.getPageLink());
//                        intent.putExtra("language", item.getLanguage());
//                        intent.putExtra("channelType", item.getChannelType());
//
//                        intent.putExtra("winTitle", item.getWinTitle());
//
//
//
//                        startActivity(intent);
//
//                    }else{
//
////
//
//
//                        SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
//                        SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy hh:mm a", Locale.ENGLISH);
//                        Date date = null;
//                        try {
//                            date = inputFormat.parse(item.getGiveawayStartdate());
//                        } catch (ParseException e) {
//                            throw new RuntimeException(e);
//                        }
//                        String output = outputFormat.format(date);
//
//
//                        callback.onButtonClicked("This giveaway will start on "+output);
//
//
//
//                    }
//
//
//
//
//                });
//
//                binding.recyclerViewPredictionType7.setLayoutManager(new LinearLayoutManager(getApplicationContext(), LinearLayoutManager.HORIZONTAL, false));
//                // binding.recyclerViewPredictionType7.setLayoutManager(gridLayoutManager);
//                binding.recyclerViewPredictionType7.setAdapter(adapterGiveaway7);
//
//
////                binding.recyclerViewPredictionType7.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
////                binding.recyclerViewPredictionType7.setAdapter(adapterGiveaway7);
//                adapterGiveaway7.notifyDataSetChanged();
//
//                binding.shimmerLayout.setVisibility(View.GONE);
//                adapterGiveaway7.setOnCountdownFinishListener((position, item) -> {
//                    // reload API again when timer finishes
//                    apiGiveAwayType7.getapigiveawayType7(savetypeDecision,new APIGiveAwayType7.AuthResponseCallback() {
//                        @Override
//                        public void onSuccess(List<RepoGiveawayContest> refreshedList) {
//                            adapterGiveaway7.clearData();
//                            adapterGiveaway7.getData().addAll(refreshedList);
//                            adapterGiveaway7.notifyDataSetChanged();
//                            binding.shimmerLayout.setVisibility(View.GONE);
//                        }
//
//                        @Override
//                        public void onError(String errorCode) {
//
////                            if(errorCode.equals("400")){
////                                binding.alerterror.nodataError.setVisibility(View.VISIBLE);
////                                adapterGiveaway.clearData();
////                                adapterGiveaway.notifyDataSetChanged();
////                            }else{
////                                binding.shimmerLayout.setVisibility(View.GONE);
////                                if (callback != null) {
////                                    callback.onButtonClicked(getString(R.string.error_api));
////                                }
////                            }
//
//
//                        }
//                    });
//                });
//
//            }
//
//            @Override
//            public void onError(String errorCode) {
//               // binding.specialTitle.setVisibility(View.GONE);
//                binding.shimmerLayout.setVisibility(View.GONE);
//                if("404".equals(errorCode)){
//                    binding.specialTitle.setVisibility(View.GONE);
//                }else{
//
//                }
////                if(errorCode.equals("400")){
////                    binding.shimmerLayout.setVisibility(View.GONE);
////                    binding.alerterror.nodataError.setVisibility(View.VISIBLE);
////                }else{
////                    binding.shimmerLayout.setVisibility(View.GONE);
////                    if (callback != null) {
////                        callback.onButtonClicked(getString(R.string.error_api));
////                    }
////                }
//
//            }
//
//
//        });
//    }
}