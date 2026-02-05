public class DirectoryNode extends FSNode {

    private MyLinkedList<FSNode> children;
    private MyHashMap<String, FSNode> contentMap; 

    public DirectoryNode(String name) {
        super(name, null, 0, AccessLevel.USER);
        this.children = new MyLinkedList<>();
        this.contentMap = new MyHashMap<>();
    }

    public MyLinkedList<FSNode> getChildren() {
        return children;
    }

    public void addChild(FSNode child) {
        child.setParent(this);
        children.addLast(child);
        contentMap.put(child.getName(), child); 
    }

    public boolean removeChild(FSNode child) {
        boolean listRemoved = children.remove(child);
        
        if (listRemoved) {
             contentMap.remove(child.getName());
        }
        
        return listRemoved;
    }

    public FSNode findChildByName(String name) {
        return contentMap.get(name); 
    }
    
    public void updateMetadataRecursively() {
        
        MyLinkedList.Node<FSNode> cur = children.getHead();
        while (cur != null) {
            FSNode child = cur.data;
            if (child.isDirectory()) {
                ((DirectoryNode) child).updateMetadataRecursively();
            }
            cur = cur.next;
        }

        int totalSize = 0;
        MyDate latest = null;
        boolean allSystem = true;
        boolean hasAnyChild = false;

        cur = children.getHead();
        while (cur != null) {
            FSNode child = cur.data;
            hasAnyChild = true;

            totalSize += child.getSize();

            MyDate childDate = child.getLastModified();
            if (childDate != null) {
                if (latest == null || childDate.compareTo(latest) > 0) {
                    latest = childDate;
                }
            }
        
            if (child.getAccess() != AccessLevel.SYSTEM) {
                allSystem = false;
            }

            cur = cur.next;
        }

        if (!hasAnyChild) {
            this.size = 0;
            this.lastModified = null;
            this.access = AccessLevel.USER;
            return;
        }

        this.size = totalSize;
        this.lastModified = latest;
        this.access = allSystem ? AccessLevel.SYSTEM : AccessLevel.USER;
    }

    @Override
    public boolean isDirectory() {
        return true;
    }
}