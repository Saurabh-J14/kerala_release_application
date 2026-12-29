package com.techlabs.apdcl.view.activity;


import com.techlabs.apdcl.Utils.ResponseDataUtils;
import android.content.pm.ActivityInfo;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.text.TextUtils;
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

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFColor;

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
        adapter = new PdfAdapter(this, pdfUris, uri -> {
            if (PdfAdapter.getFileName(uri).toLowerCase().endsWith(".xlsx")) openExcel(uri);
            else openPdf(uri);
        });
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

        File[] files = folder.listFiles((dir, name) -> name != null && (name.toLowerCase().endsWith(".pdf") || name.toLowerCase().endsWith(".xlsx")));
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
                .setMessage("This permanently removes the report " + (count == 1 ? "file" : "files") + " from this phone. This can't be undone.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> deleteSelectedReports())
                .show();
    }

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

    private void openExcel(Uri uri) {
        String title = PdfAdapter.getReportTitle(PdfAdapter.getFileName(uri));
        binding.toolbar.setTitle(title);
        binding.toolbar.setSubtitle("Opening...");
        new Thread(() -> {
            try (java.io.InputStream input = getContentResolver().openInputStream(uri);
                 Workbook workbook = WorkbookFactory.create(input)) {
                DataFormatter formatter = new DataFormatter(java.util.Locale.US);
                StringBuilder html = new StringBuilder("<html><head><meta name='viewport' content='width=device-width, initial-scale=1, minimum-scale=0.2, maximum-scale=5'><style>"
                        + "body{font-family:sans-serif;margin:8px;padding-bottom:72px;color:#1B2A44}h3{color:#183883;font-size:15px;margin:10px 0 6px}"
                        + "table{border-collapse:collapse;font-size:12px}td{border:1px solid #CBD5E1;padding:5px 7px;white-space:nowrap}td[colspan]{white-space:normal}</style></head><body>");

                for (Sheet sheet : workbook) {
                    html.append("<h3>").append(TextUtils.htmlEncode(sheet.getSheetName())).append("</h3><table>");
                    int numColumns = 0;
                    for (Row row : sheet) numColumns = Math.max(numColumns, row.getLastCellNum());
                    for (int r = sheet.getFirstRowNum(); r <= sheet.getLastRowNum(); r++) {
                        Row row = sheet.getRow(r);
                        html.append("<tr>");
                        for (int c = 0; c < numColumns; c++) {
                            String span = "";
                            boolean covered = false; // inside a merged area that started earlier
                            for (CellRangeAddress range : sheet.getMergedRegions()) {
                                if (!range.isInRange(r, c)) continue;
                                covered = range.getFirstRow() != r || range.getFirstColumn() != c;
                                span = " colspan='" + (range.getLastColumn() - range.getFirstColumn() + 1) + "' rowspan='" + (range.getLastRow() - range.getFirstRow() + 1) + "'";
                            }
                            if (covered) continue;

                            Cell cell = row == null ? null : row.getCell(c);
                            String style = "";
                            if (cell != null) {
                                CellStyle cellStyle = cell.getCellStyle();
                                if (workbook.getFontAt(cellStyle.getFontIndex()).getBold()) style += "font-weight:bold;";
                                if (cell.getCellType() == CellType.NUMERIC) style += "text-align:right;";
                                if (cellStyle.getFillPattern() == FillPatternType.SOLID_FOREGROUND && cellStyle.getFillForegroundColorColor() instanceof XSSFColor) {
                                    String argb = ((XSSFColor) cellStyle.getFillForegroundColorColor()).getARGBHex();
                                    if (argb != null) style += "background:#" + argb.substring(2) + ";";
                                }
                            }
                            html.append("<td").append(span).append(" style='").append(style).append("'>")
                                    .append(cell == null ? "" : TextUtils.htmlEncode(formatter.formatCellValue(cell))).append("</td>");
                        }
                        html.append("</tr>");
                    }
                    html.append("</table>");
                }
                html.append("</body></html>");

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    binding.toolbar.setSubtitle("Excel");
                    binding.pdfRecyclerView.setVisibility(View.GONE);
                    binding.excelView.getSettings().setBuiltInZoomControls(true);
                    binding.excelView.getSettings().setDisplayZoomControls(false);
                    binding.excelView.getSettings().setUseWideViewPort(true);
                    binding.excelView.loadDataWithBaseURL(null, html.toString(), "text/html", "UTF-8", null);
                    binding.excelView.setVisibility(View.VISIBLE);
                    isPdfViewVisible = true;
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    showListHeader();
                    ResponseDataUtils.showSnackbar(null, this, "Failed to open Excel");
                });
            }
        }).start();
    }

    private void exitPdfViewer() {
        binding.excelView.setVisibility(View.GONE);
        binding.excelView.loadUrl("about:blank");
        binding.pdfRecyclerView.setVisibility(View.VISIBLE);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        binding.toolbar.setVisibility(View.VISIBLE);
        binding.pdfRecyclerView.clearOnScrollListeners();
        binding.pdfRecyclerView.setZoomEnabled(false);
        setupListRecycler();
        showListHeader();
        isPdfViewVisible = false;
    }

}
