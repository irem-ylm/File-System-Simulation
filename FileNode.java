public class FileNode extends FSNode {

    private String extension;

    public FileNode(String name, String extension, MyDate lastModified,
                    int size, AccessLevel access) {

        super(name, lastModified, size, access);
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }

    @Override
    public boolean isDirectory() {
        return false;
    }

    @Override
    public String toString() {
        String dateStr = (lastModified == null) ? "N/A" : lastModified.toString();
        return "[FILE] " + name + "." + extension +
                " | size=" + size +
                " | date=" + dateStr +
                " | access=" + access;
    }
}

