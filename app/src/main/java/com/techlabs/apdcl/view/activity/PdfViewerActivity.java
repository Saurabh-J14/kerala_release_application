package com.techlabs.apdcl.view.activity;


import com.techlabs.apdcl.Utils.ResponseDataUtils;
import android.content.pm.ActivityInfo;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.techlabs.apdcl.R;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.techlabs.apdcl.Utils.custom.PdfPageAdapter;
import com.techlabs.apdcl.Utils.custom.PdfAdapter;
import com.techlabs.apdcl.databinding.ActivityPdfViewerBinding;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PdfViewerActivity extends AppCompatActivity {
    private static final String ROOT_FOLDER = "T-LABS-NetAnalysis";
    private static final String ANALYSIS_REPORT_FOLDER = "AnalysisReport";
    private static final String FILE_PROVIDER_AUTHORITY = "com.techlabs.apdcl.fileprovider";

    private ActivityPdfViewerBinding binding;
    private final List<Uri> pdfUris = new ArrayList<>();
    private PdfAdapter adapter;
    private boolean isPdfViewVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        binding = ActivityPdfViewerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setTitle("Analysis Reports");
        setSupportActionBar(binding.toolbar);

        setupListRecycler();

        File documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
        File appDataDir = new File(documentsDir, ROOT_FOLDER);
        File directory = new File(appDataDir, ANALYSIS_REPORT_FOLDER);
        loadPdfsFromFolder(directory);

        handleBackPress();
    }

    private void setupListRecycler() {
        adapter = new PdfAdapter(this, pdfUris, this::openPdf);
        adapter.setOnSelectionChanged(this::onSelectionChanged);
        binding.pdfRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.pdfRecyclerView.setAdapter(adapter);
    }

    private void handleBackPress() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (isPdfViewVisible) {
                    exitPdfViewer();
                } else if (adapter != null && adapter.isSelectionMode()) {
                    // Back leaves selection without deleting
                    adapter.clearSelection();
                } else {
                    setEnabled(false);
                    onBackPressed();
                }
            }
        });

    }

    private void loadPdfsFromFolder(File folder) {
        pdfUris.clear();
        if (!folder.exists() || !folder.isDirectory()) {
            adapter.notifyDataSetChanged();
            showListHeader();
            ResponseDataUtils.showSnackbar(null, this, "AnalysisReport folder not found");
            return;
        }

        File[] files = folder.listFiles((dir, name) -> name != null && name.toLowerCase().endsWith(".pdf"));
        if (files != null) {
            java.util.Arrays.sort(files, (f1, f2) -> Long.compare(f2.lastModified(), f1.lastModified()));
            for (File file : files) {
                Uri fileUri = FileProvider.getUriForFile(this, FILE_PROVIDER_AUTHORITY, file);
                pdfUris.add(fileUri);
            }
        }

        adapter.notifyDataSetChanged();
        showListHeader();
    }

    // Selection mode: "n selected" in the toolbar with Select all / Delete
    private void onSelectionChanged() {
        if (adapter.isSelectionMode()) {
            int count = adapter.getSelectedUris().size();
            binding.toolbar.setTitle(count + " selected");
            binding.toolbar.setSubtitle(null);
        } else {
            showListHeader();
        }
        invalidateOptionsMenu();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (!isPdfViewVisible && adapter != null && adapter.isSelectionMode()) {
            getMenuInflater().inflate(R.menu.pdf_select_menu, menu);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_select_all) {
            adapter.selectAll();
            return true;
        } else if (item.getItemId() == R.id.action_delete_reports) {
            confirmDeleteReports();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmDeleteReports() {
        int count = adapter.getSelectedUris().size();
        new AlertDialog.Builder(this)
                .setTitle("Delete " + count + (count == 1 ? " report?" : " reports?"))
                .setMessage("This permanently removes the PDF " + (count == 1 ? "file" : "files") + " from this phone. This can't be undone.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> deleteSelectedReports())
                .show();
    }

    // Permanently deletes the selected PDFs from Documents/T-LABS-NetAnalysis/AnalysisReport
    private void deleteSelectedReports() {
        File folder = new File(new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), ROOT_FOLDER), ANALYSIS_REPORT_FOLDER);
        int deleted = 0, failed = 0;
        for (Uri uri : new ArrayList<>(adapter.getSelectedUris())) {
            File file = new File(folder, PdfAdapter.getFileName(uri));
            if (file.exists() && file.delete()) deleted++;
            else failed++;
        }
        adapter.getSelectedUris().clear();
        invalidateOptionsMenu();
        loadPdfsFromFolder(folder);
        String msg = deleted + (deleted == 1 ? " report deleted" : " reports deleted") + (failed > 0 ? ", " + failed + " could not be deleted" : "");
        ResponseDataUtils.showSnackbar(null, this, msg);
    }

    private void showListHeader() {
        binding.toolbar.setTitle("Analysis Reports");
        binding.toolbar.setSubtitle(pdfUris.isEmpty() ? null : pdfUris.size() + (pdfUris.size() == 1 ? " report" : " reports"));
        binding.emptyView.setVisibility(pdfUris.isEmpty() ? View.VISIBLE : View.GONE);
        binding.pageIndicator.setVisibility(View.GONE);
    }

    private void openPdf(Uri uri) {
        try {
            // setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);

            ParcelFileDescriptor fd = getContentResolver().openFileDescriptor(uri, "r");
            PdfRenderer renderer = new PdfRenderer(fd);

            PdfPageAdapter pageAdapter = new PdfPageAdapter(this, renderer);

            // binding.toolbar.setVisibility(View.GONE);
            int pageCount = renderer.getPageCount();
            String fileName = uri.getLastPathSegment() != null ? uri.getLastPathSegment().substring(uri.getLastPathSegment().lastIndexOf('/') + 1) : "Report";
            binding.toolbar.setTitle(PdfAdapter.getReportTitle(fileName));
            binding.toolbar.setSubtitle(pageCount + (pageCount == 1 ? " page" : " pages"));
            binding.emptyView.setVisibility(View.GONE);

            LinearLayoutManager pageLayoutManager = new LinearLayoutManager(this, RecyclerView.VERTICAL, false);
            binding.pdfRecyclerView.setLayoutManager(pageLayoutManager);
            binding.pdfRecyclerView.setAdapter(pageAdapter);
            binding.pdfRecyclerView.setZoomEnabled(true);
            binding.pageIndicator.setText("Page 1 / " + pageCount);
            binding.pageIndicator.setVisibility(View.VISIBLE);
            binding.pdfRecyclerView.clearOnScrollListeners();
            binding.pdfRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    // int first = pageLayoutManager.findFirstVisibleItemPosition();
                    View middle = recyclerView.findChildViewUnder(recyclerView.getWidth() / 2f, recyclerView.getHeight() / 2f);
                    int first = middle != null ? recyclerView.getChildAdapterPosition(middle) : pageLayoutManager.findFirstVisibleItemPosition();
                    if (first != RecyclerView.NO_POSITION) {
                        binding.pageIndicator.setText("Page " + (first + 1) + " / " + pageCount);
                    }
                }
            });

            isPdfViewVisible = true;

        } catch (Exception e) {
            e.printStackTrace();
            ResponseDataUtils.showSnackbar(null, this, "Failed to open PDF");
        }
    }

    private void exitPdfViewer() {
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        binding.toolbar.setVisibility(View.VISIBLE);
        binding.pdfRecyclerView.clearOnScrollListeners();
        binding.pdfRecyclerView.setZoomEnabled(false);
        setupListRecycler();
        showListHeader();
        isPdfViewVisible = false;
    }

}
