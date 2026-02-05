public abstract class FSNode {

    protected String name;
    protected MyDate lastModified;
    protected int size;
    protected AccessLevel access;
    protected DirectoryNode parent;  

    public FSNode(String name, MyDate lastModified, int size, AccessLevel access) {
        this.name = name;
        this.lastModified = lastModified;
        this.size = size;
        this.access = access;
        this.parent = null;
    }

    public String getName() {
        return name;
    }

    public MyDate getLastModified() {
        return lastModified;
    }

    public int getSize() {
        return size;
    }

    public AccessLevel getAccess() {
        return access;
    }

    public DirectoryNode getParent() {
        return parent;
    }

    public void setParent(DirectoryNode parent) {
        this.parent = parent;
    }

    
    public abstract boolean isDirectory();

  
    public String getFullPath() {
        if (parent == null) {
            return "\\" + name;
        }
        return parent.getFullPath() + "\\" + name;
    }
}
