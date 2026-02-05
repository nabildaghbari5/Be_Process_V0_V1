package com.beprocess.ged.ged_cloud.service;

import java.time.LocalDateTime;

public interface FileSystemItem {
    Integer getId();
    String getNom();
    String getPath();
    String getType();
    Long getTaille();
    LocalDateTime getDateModification();
    boolean isFolder();
}
