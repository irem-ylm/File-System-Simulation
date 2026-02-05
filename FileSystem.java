import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class FileSystem {

    private DirectoryNode root;
    private DirectoryNode current;
    private Scanner input;

    public FileSystem(String filePath) {
        input = new Scanner(System.in);
        loadFromFile(filePath);
        current = root;
    }

    public DirectoryNode getCurrent() {
        return current;
    }

    private void loadFromFile(String path) {
        DirectoryNode[] dirStack = new DirectoryNode[200]; 

        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                int indent = countLeadingTabsOrSpaces(line);
                String trimmed = line.trim();

                if (trimmed.startsWith("\\")) {
                    String dirName = trimmed.substring(1);
                    DirectoryNode newDir = new DirectoryNode(dirName);

                    if (indent == 0) {
                        root = newDir;
                    } else {
                        DirectoryNode parent = dirStack[indent - 1];
                        parent.addChild(newDir);
                    }
                    dirStack[indent] = newDir;
                }
                else {
                    String[] parts = trimmed.split("##");
                    String fullName = parts[0];
                    String dateString = parts[1];
                    int size = Integer.parseInt(parts[2]);
                    AccessLevel access = AccessLevel.valueOf(parts[3]);

                    int dot = fullName.lastIndexOf(".");
                    String name = fullName.substring(0, dot);
                    String ext = fullName.substring(dot + 1);

                    MyDate date = MyDate.parse(dateString);
                    FileNode file = new FileNode(name, ext, date, size, access);

                    DirectoryNode parent = dirStack[indent - 1];
                    parent.addChild(file);
                }
            }

            if (root != null)
                root.updateMetadataRecursively(); 

        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    private int countLeadingTabsOrSpaces(String s) {
        int count = 0;
        for (char c : s.toCharArray()) {
            if (c == '\t' || c == ' ') count++;
            else break;
        }
        return count; 
    }

    public void changeToSubdirectory(String name) {
        
        FSNode child = current.findChildByName(name);

        if (child == null) {
            System.out.println("Error: No such directory: " + name);
            return;
        }

        if (!child.isDirectory()) {
            System.out.println("Error: This is a file, not a directory.");
            return;
        }

        if (child.getAccess() == AccessLevel.SYSTEM) {
            System.out.println("Warning: You are entering a SYSTEM directory.");
            System.out.print("Do you approve this change? (Y/N): ");
            String approval = input.nextLine();
            
            if (!approval.equalsIgnoreCase("Y")) {
                System.out.println("Change aborted by user.");
                return;
            }
        }

        current = (DirectoryNode) child;
        System.out.println("Current directory: " + current.getFullPath());
    }

    public void goUp() {
        if (current.getParent() == null) {
            System.out.println("You are already at root directory.");
            return;
        }
        current = current.getParent();
        System.out.println("Current directory: " + current.getFullPath());
    }

    public void addDirectory(String name) {
        if (current.getAccess() != AccessLevel.USER) {
            System.out.println("Error: Cannot create directory in a SYSTEM directory.");
            return;
        }

        if (current.findChildByName(name) != null) {
            System.out.println("Error: A file or directory with this name already exists.");
            return;
        }

        DirectoryNode newDir = new DirectoryNode(name);
        current.addChild(newDir);
        root.updateMetadataRecursively();
        System.out.println("Directory created: " + newDir.getFullPath());
    }

    public void addFile(String name, String ext, int size, AccessLevel access, MyDate date) {
        if (current.getAccess() != AccessLevel.USER) {
            System.out.println("Error: Cannot create a file in a SYSTEM directory.");
            return;
        }

        if (current.findChildByName(name) != null) {
            System.out.println("Error: A file or directory with this name already exists.");
            return;
        }

        FileNode f = new FileNode(name, ext, date, size, access);
        current.addChild(f);

        root.updateMetadataRecursively();
        System.out.println("File created: " + f.getFullPath());
    }

    public void deleteFile(String name) {
        FSNode target = current.findChildByName(name);

        if (target == null || target.isDirectory()) {
            System.out.println("Error: File not found or is a directory.");
            return;
        }

        if (target.getAccess() == AccessLevel.SYSTEM) {
            System.out.println("Error: SYSTEM files cannot be deleted.");
            return;
        }

        current.removeChild(target);
        root.updateMetadataRecursively(); 

        System.out.println("File deleted: " + target.getFullPath());
    }

    public void deleteDirectory(String name) {
        FSNode target = current.findChildByName(name);

        if (target == null) {
            System.out.println("Error: Directory not found.");
            return;
        }

        if (!target.isDirectory()) {
            System.out.println("Error: This is a file, not a directory.");
            return;
        }

        DirectoryNode dir = (DirectoryNode) target;

        if (dir == root) {
            System.out.println("Error: Root directory cannot be deleted.");
            return;
        }

        if (dir.getAccess() == AccessLevel.SYSTEM) {
            System.out.println("Error: SYSTEM directory cannot be deleted.");
            return;
        }

        if (containsSystemNode(dir)) {
            System.out.println("Error: Directory contains SYSTEM files/directories. Delete not allowed.");
            return;
        }

        current.removeChild(dir);
        root.updateMetadataRecursively();

        System.out.println("Directory deleted: " + dir.getFullPath());
    }

    private boolean containsSystemNode(DirectoryNode dir) {
        MyLinkedList.Node<FSNode> cur = dir.getChildren().getHead();

        while (cur != null) {
            FSNode child = cur.data;

            if (child.getAccess() == AccessLevel.SYSTEM)
                return true;

            if (child.isDirectory()) {
                if (containsSystemNode((DirectoryNode) child))
                    return true;
            }

            cur = cur.next;
        }
        return false;
    }

    public void searchByName(String name) {
        System.out.println("Searching by name: " + name);
        searchByNameRecursive(current, name);
    }

    private void searchByNameRecursive(DirectoryNode dir, String name) {
        MyLinkedList.Node<FSNode> cur = dir.getChildren().getHead();
        while (cur != null) {
            FSNode child = cur.data;
            if (child.getName().equals(name))
                System.out.println("> " + child.getFullPath());

            if (child.isDirectory())
                searchByNameRecursive((DirectoryNode) child, name);

            cur = cur.next;
        }
    }

    public void searchByExtension(String ext) {
        System.out.println("Searching by extension: " + ext);
        searchByExtensionRecursive(current, ext);
    }

    private void searchByExtensionRecursive(DirectoryNode dir, String ext) {
        MyLinkedList.Node<FSNode> cur = dir.getChildren().getHead();

        while (cur != null) {
            FSNode child = cur.data;

            if (!child.isDirectory()) {
                FileNode f = (FileNode) child;
                if (f.getExtension().equals(ext))
                    System.out.println("> " + child.getFullPath());
            } else {
                searchByExtensionRecursive((DirectoryNode) child, ext);
            }

            cur = cur.next;
        }
    }

    public void searchInCurrentByName(String name) {
        System.out.println("Searching only in current directory (O(1) check) for: " + name);

        FSNode node = current.findChildByName(name); 

        if (node != null) {
            System.out.println("> FOUND: " + node.getFullPath());
        } else {
            System.out.println("No match found.");
        }
    }

    public void listContents() {

        if (current.getAccess() != AccessLevel.USER) {
            System.out.println("Error: Cannot list a SYSTEM directory.");
            return;
        }

        System.out.println("Contents of: " + current.getFullPath());
        System.out.println("-------------------------------------");

        MyLinkedList.Node<FSNode> cur = current.getChildren().getHead();

        if (cur == null) {
            System.out.println("(Empty directory)");
            return;
        }

        while (cur != null) {
            printNodeInfo(cur.data);
            cur = cur.next;
        }
    }

    private void printNodeInfo(FSNode node) {
        String type = node.isDirectory() ? "[DIR]" : "[FILE]";
        String name = node.isDirectory() ? node.getName() : node.getName() + "." + ((FileNode)node).getExtension();
        String date = (node.getLastModified() == null) ? "N/A" : node.getLastModified().toString();

        System.out.printf("%-6s %-30s size=%-8d date=%-12s access=%s\n",
                type, name, node.getSize(), date, node.getAccess());
    }
}