package com.techlabs.apdcl.Utils.custom;

import android.content.Context;
import android.graphics.pdf.PdfRenderer;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class PdfPageAdapter extends RecyclerView.Adapter<PdfPageAdapter.PageHolder> {

    private final PdfRenderer renderer;
    private final Context context;

    public PdfPageAdapter(Context ctx, PdfRenderer r) {
        context = ctx;
        renderer = r;
    }

    @NonNull
    @Override
    public PageHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        PdfPageView view = new PdfPageView(context);
        // Page look: side/bottom margin, white paper with a light shadow
        int margin = (int) (10 * context.getResources().getDisplayMetrics().density);
        RecyclerView.LayoutParams params = new RecyclerView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(margin, margin, margin, 0);
        view.setLayoutParams(params);
        view.setHorizontalInset(margin);
        view.setBackgroundColor(android.graphics.Color.WHITE);
        view.setElevation(3 * context.getResources().getDisplayMetrics().density);
        return new PageHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PageHolder holder, int position) {
        PdfRenderer.Page page = renderer.openPage(position);
        holder.view.setPage(page);
        page.close();
    }

    @Override
    public int getItemCount() {
        return renderer.getPageCount();
    }

    static class PageHolder extends RecyclerView.ViewHolder {
        PdfPageView view;
        PageHolder(@NonNull PdfPageView v) {
            super(v);
            view = v;
        }
    }
}

