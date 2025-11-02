package scrollmanagement;

import java.io.File;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a digital scroll within the Virtual Scroll Access System (VSAS).
 * Each scroll corresponds to an uploaded binary file and contains identifying
 * information such as ID, name, uploader, and timestamps.
 */
public class Scroll implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String scrollId;
    private String scrollName;
    private String uploaderId;
    private final LocalDateTime uploadDate;
    private LocalDateTime lastModified;
    private File binaryFile;
    private int downloadCount;
    private int uploadCount;

    /**
     * Constructs a new scroll uploaded by a specific user.
     *
     * @param scrollName  The unique name of the scroll.
     * @param uploaderId  The unique ID of the user uploading this scroll.
     * @param binaryFile  The binary file representing the scroll.
     */
    public Scroll(String scrollName, String uploaderId, File binaryFile) {
        this.scrollId = UUID.randomUUID().toString();
        this.scrollName = scrollName;
        this.uploaderId = uploaderId;
        this.uploadDate = LocalDateTime.now();
        this.lastModified = this.uploadDate;
        this.binaryFile = binaryFile;
        this.downloadCount = 0;
        this.uploadCount = 1;
    }

    public String getScrollId() {
        return scrollId;
    }

    public String getScrollName() {
        return scrollName;
    }

    public void setScrollName(String scrollName) {
        this.scrollName = scrollName;
        updateLastModified();
    }

    public String getUploaderId() {
        return uploaderId;
    }

    public LocalDateTime getUploadDate() {
        return uploadDate;
    }

    public LocalDateTime getLastModified() {
        return lastModified;
    }

    public File getBinaryFile() {
        return binaryFile;
    }

    public void setBinaryFile(File binaryFile) {
        this.binaryFile = binaryFile;
        updateLastModified();
    }

    public void setUploaderId(String uploaderId) {
        this.uploaderId = uploaderId;
    }

    public int getDownloadCount() {
        return downloadCount;
    }

    public int getUploadCount() {
        return uploadCount;
    }

    public void incrementDownloadCount() {
        this.downloadCount++;
    }

    public void incrementUploadCount() {
        this.uploadCount++;
    }

    private void updateLastModified() {
        this.lastModified = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Scroll{" +
                "scrollId='" + scrollId + '\'' +
                ", scrollName='" + scrollName + '\'' +
                ", uploaderId='" + uploaderId + '\'' +
                ", uploadDate=" + uploadDate +
                ", lastModified=" + lastModified +
                ", downloads=" + downloadCount +
                ", uploads=" + uploadCount +
                '}';
    }
}
