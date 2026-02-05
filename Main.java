
import java.util.Scanner;


public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        FileSystem fs = new FileSystem("filesystem.txt");

        System.out.println("=== My FileZilla System ===");
        System.out.println("File system loaded successfully.");

        while (true) {

            System.out.println("\nCurrent directory: " + fs.getCurrent().getFullPath());
            System.out.println("-------------------------------------");

            System.out.println("1) Change directory (cd sub)");
            System.out.println("2) Go up (cd ..)");
            System.out.println("3) Add directory");
            System.out.println("4) Add file");
            System.out.println("5) Delete directory");
            System.out.println("6) Delete file");
            System.out.println("7) Search by name ");
            System.out.println("8) Search by extension");
            System.out.println("9) Search in current directory by name");
            System.out.println("10) List contents");
            System.out.println("0) Exit");

            System.out.print("Select an option: ");
            
            if (!input.hasNextInt()) {
                System.out.println("Invalid input. Please enter a number.");
                input.nextLine(); 
                continue;
            }
            
            int option = input.nextInt();
            input.nextLine(); 

            if (option == 0) {
                System.out.println("Exiting program...");
                break;
            }

            try {
                switch (option) {
                    case 1:
                        System.out.print("Enter subdirectory name: ");
                        String sub = input.nextLine();
                        fs.changeToSubdirectory(sub);
                        break;

                    case 2:
                        fs.goUp();
                        break;

                    case 3:
                        System.out.print("Enter new directory name: ");
                        String dname = input.nextLine();
                        fs.addDirectory(dname);
                        break;

                    case 4:
                        System.out.print("Enter file name (without extension): ");
                        String fname = input.nextLine();

                        System.out.print("Enter file extension: ");
                        String ext = input.nextLine();

                        System.out.print("Enter file size: ");
                        int fsize = input.nextInt();
                        input.nextLine();

                        System.out.print("Enter access level (USER or SYSTEM): ");
                        String acc = input.nextLine().toUpperCase();
                        AccessLevel access = AccessLevel.valueOf(acc);

                        System.out.print("Enter date (day.month.year): ");
                        String dateStr = input.nextLine();
                        MyDate date = MyDate.parse(dateStr);

                        fs.addFile(fname, ext, fsize, access, date);
                        break;

                    case 5:
                        System.out.print("Enter directory name to delete: ");
                        String delDir = input.nextLine();
                        fs.deleteDirectory(delDir);
                        break;

                    case 6:
                        System.out.print("Enter file name to delete: ");
                        String delFile = input.nextLine();
                        fs.deleteFile(delFile);
                        break;

                    case 7:
                        System.out.print("Enter name to search: ");
                        String sName = input.nextLine();
                        fs.searchByName(sName);
                        break;

                    case 8:
                        System.out.print("Enter extension: ");
                        String sExt = input.nextLine();
                        fs.searchByExtension(sExt);
                        break;

                    case 9:
                        System.out.print("Enter name: ");
                        String sName2 = input.nextLine();
                        fs.searchInCurrentByName(sName2);
                        break;

                    case 10:
                        fs.listContents();
                        break;

                    default:
                        System.out.println("Invalid option. Try again.");
                }
            } catch (Exception e) {
                System.out.println("\n--- An unexpected error occurred: ---");
                System.out.println(e.getMessage());
            }
        }

        input.close();
    }
}