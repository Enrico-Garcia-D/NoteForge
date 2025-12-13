package com.example.learningresourceactivity.activities;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.learningresourceactivity.R;

public class PreviewActivity extends AppCompatActivity {

    private WebView webView;
    private ImageView imageView, btnDownload;
    private VideoView videoView;

    private String fileUrl;
    private String fileName;
    private String fileType;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preview);

        webView = findViewById(R.id.webView);
        imageView = findViewById(R.id.imageView);
        videoView = findViewById(R.id.videoView);
        btnDownload = findViewById(R.id.btnDownload);

        fileUrl = getIntent().getStringExtra("fileUrl");
        fileName = getIntent().getStringExtra("fileName");
        fileType = getIntent().getStringExtra("fileType");

        if (fileUrl == null || fileType == null) {
            Toast.makeText(this, "Invalid file", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        previewFile(fileUrl, fileType.toLowerCase());

        btnDownload.setOnClickListener(v -> downloadFile(fileUrl, fileName));
    }

    private void hideAllPreviews() {
        webView.setVisibility(View.GONE);
        imageView.setVisibility(View.GONE);
        videoView.setVisibility(View.GONE);
    }

    private void previewFile(String url, String type) {
        hideAllPreviews();

        switch (type) {
            case "pdf":
            case "doc":
            case "docx":
            case "ppt":
            case "pptx":
            case "xls":
            case "xlsx":
                // Use Google Docs Viewer for PDFs and office files
                webView.setVisibility(View.VISIBLE);
                webView.getSettings().setJavaScriptEnabled(true);
                webView.setWebViewClient(new WebViewClient());
                String googleDocsUrl = "https://docs.google.com/gview?embedded=true&url="
                        + Uri.encode(url + "&t=" + System.currentTimeMillis());
                webView.loadUrl(googleDocsUrl);
                break;

            case "jpg":
            case "jpeg":
            case "png":
            case "gif":
                imageView.setVisibility(View.VISIBLE);
                Glide.with(this)
                        .load(url)
                        .skipMemoryCache(true)
                        .into(imageView);
                break;

            case "mp4":
            case "mov":
                videoView.setVisibility(View.VISIBLE);
                videoView.setVideoURI(Uri.parse(url));
                videoView.start();
                break;

            default:
                Toast.makeText(this, "No preview available for this file type", Toast.LENGTH_SHORT).show();
                break;
        }
    }

    private void downloadFile(String url, String name) {
        if (url == null || name == null) return;

        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
        request.setTitle(name);
        request.setDescription("Downloading...");
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name);

        DownloadManager manager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        if (manager != null) manager.enqueue(request);

        Toast.makeText(this, "Downloading...", Toast.LENGTH_SHORT).show();
    }
}
