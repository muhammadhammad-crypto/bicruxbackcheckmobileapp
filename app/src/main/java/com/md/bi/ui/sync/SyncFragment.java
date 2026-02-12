package com.md.bi.ui.sync;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.gson.JsonObject;
import com.koushikdutta.async.future.FutureCallback;
import com.koushikdutta.ion.Ion;
import com.md.bi.Database.AppDatabase;
import com.md.bi.Database.DBEntity.AssetEntity;
import com.md.bi.R;
import com.md.bi.helper.Utility;
import com.md.bi.logger.AppLogger;

import java.io.File;
import java.util.List;
import java.util.concurrent.Executors;

public class SyncFragment extends Fragment {

    private Button btnSyncFiles;
    private TextView tvImageCount, tvAudioCount, tvProgressStatus;
    private LinearLayout progressLayout;
    private AppDatabase roomDb;
    private int filesToSync = 0;
    private int fileSyncCount = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sync, container, false);

        btnSyncFiles = view.findViewById(R.id.btnSyncFiles);
        tvImageCount = view.findViewById(R.id.tvImageCount);
        tvAudioCount = view.findViewById(R.id.tvAudioCount);
        progressLayout = view.findViewById(R.id.progressLayout);
        tvProgressStatus = view.findViewById(R.id.tvProgressStatus);

        roomDb = AppDatabase.getDatabase(requireContext());

        btnSyncFiles.setOnClickListener(v -> startSyncProcess());

        loadDatabaseCounts();

        return view;
    }

    private void loadDatabaseCounts() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<AssetEntity> allAssets = roomDb.assetDao().getAllAssets();

            int imageCount = 0;
            int audioCount = 0;

            if (allAssets != null) {
                for (AssetEntity asset : allAssets) {
                    if (asset.getType() != null) {
                        if (asset.getType().equalsIgnoreCase("image")) {
                            imageCount++;
                        } else if (asset.getType().equalsIgnoreCase("audio")) {
                            audioCount++;
                        }
                    }
                }
            }

            int finalImageCount = imageCount;
            int finalAudioCount = audioCount;

            getActivity().runOnUiThread(() -> {
                tvImageCount.setText(String.valueOf(finalImageCount));
                tvAudioCount.setText(String.valueOf(finalAudioCount));
            });
        });
    }

    private void startSyncProcess() {
        if (!Utility.isNetworkAvailable(requireContext())) {
            Toast.makeText(getContext(), "No internet connection", Toast.LENGTH_SHORT).show();
            return;
        }

        progressLayout.setVisibility(View.VISIBLE);
        btnSyncFiles.setEnabled(false);
        tvProgressStatus.setText("Preparing files...");

        Executors.newSingleThreadExecutor().execute(() -> {
            List<AssetEntity> allAssets = roomDb.assetDao().getAllAssets();

            if (allAssets == null || allAssets.isEmpty()) {
                endSync("No files to sync");
                return;
            }

            filesToSync = allAssets.size();
            fileSyncCount = 0;

            getActivity().runOnUiThread(() ->
                    tvProgressStatus.setText("Syncing 0/" + filesToSync + " files...")
            );

            for (AssetEntity asset : allAssets) {
                uploadFile(asset);
            }
        });
    }

    private void uploadFile(AssetEntity asset) {
        String url;
        String partName;
        if (asset.getType().equalsIgnoreCase("audio")) {
            url = getString(R.string.R3baseURL) + "syncBackCheckRespones/uploadBackcheckAudio";
            partName = "audio";
        } else {
            url = getString(R.string.R3baseURL) + "syncBackCheckRespones/uploadBackcheckImages";
            partName = "image";
        }

        File file = new File(asset.getFilePath());
        if (!file.exists()) {
            Executors.newSingleThreadExecutor().execute(() -> roomDb.assetDao().delete(asset));
            checkIfFileSyncComplete();
            return;
        }

        Ion.with(requireContext())
                .load(url)
                .setMultipartFile(partName, file)
                .setMultipartParameter("projectName", asset.getProjectName())
                .setMultipartParameter("responseCode", asset.getResponseCode())
                .setMultipartParameter("bcqResponseId", String.valueOf(asset.getBcqResponseId()))
                .setMultipartParameter("projectId", String.valueOf(asset.getProjectId()))
                .setMultipartParameter("type", asset.getType())
                .setMultipartParameter("name", asset.getAssetName())   // Sends "page1Audio" or "Image1"
                .setMultipartParameter("value", asset.getAssetValue()) // Sends "filename_without_extension"

                .asJsonObject()
                .setCallback((e, result) -> {
                    if (e == null && result != null && result.has("status") && result.get("status").getAsInt() == 200) {
                        Executors.newSingleThreadExecutor().execute(() -> {
                            roomDb.assetDao().delete(asset);
                            updateUI();
                        });
                        AppLogger.i("Sync Success", "Uploaded: " + asset.getFileName());
                    } else {
                        AppLogger.e("Sync Failed", (e != null ? e.getMessage() : "Status: " + result));
                    }
                    checkIfFileSyncComplete();
                });
    }

    private void checkIfFileSyncComplete() {
        fileSyncCount++;

        getActivity().runOnUiThread(() -> {
            tvProgressStatus.setText("Syncing " + fileSyncCount + "/" + filesToSync + " files...");

            if (fileSyncCount >= filesToSync) {
                endSync("Upload Complete");
            }
        });
    }

    private void endSync(String message) {
        getActivity().runOnUiThread(() -> {
            progressLayout.setVisibility(View.GONE);
            btnSyncFiles.setEnabled(true);
            updateUI();
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        });
    }

    private void updateUI() {
        loadDatabaseCounts();
    }
}