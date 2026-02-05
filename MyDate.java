public class MyDate implements Comparable<MyDate> {

    private int day;
    private int month;
    private int year;

    public MyDate(int day, int month, int year) {
        this.day = day;
        this.month = month;
        this.year = year;
    }

    
    public static MyDate parse(String s) {
        String[] parts = s.split("\\.");
        int d = Integer.parseInt(parts[0]);
        int m = Integer.parseInt(parts[1]);
        int y = Integer.parseInt(parts[2]);
        return new MyDate(d, m, y);
    }

    @Override
    public int compareTo(MyDate o) {
        if (this.year != o.year) {
            return this.year - o.year;
        }
        if (this.month != o.month) {
            return this.month - o.month;
        }
        return this.day - o.day;
    }

    @Override
    public String toString() {
        return day + "." + month + "." + year;
    }

 {
    
 }
}
