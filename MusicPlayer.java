      import java.util.Scanner;

public class MusicPlayer {

    // ===================== SONG + LIBRARY (Array) =====================
    static class Song {
        int id, duration;
        String title, artist;

        Song(int id, String title, String artist, int duration) {
            this.id = id; this.title = title; this.artist = artist; this.duration = duration;
        }

        void print() {
            System.out.printf("  [%d] %-20s %-18s %s%n", id, title, artist, formatTime(duration));
        }
    }

    static String formatTime(int sec) {
        return (sec / 60) + ":" + (sec % 60 < 10 ? "0" : "") + (sec % 60);
    }

    static Song[] library = {
        new Song(1, "Blinding Lights", "The Weeknd", 200),
        new Song(2, "Shape of You", "Ed Sheeran", 234),
        new Song(3, "Believer", "Imagine Dragons", 204),
        new Song(4, "Perfect", "Ed Sheeran", 263),
        new Song(5, "Counting Stars", "OneRepublic", 257),
        new Song(6, "Heat Waves", "Glass Animals", 238),
        new Song(7, "Stay", "Justin Bieber", 141),
        new Song(8, "Levitating", "Dua Lipa", 203)
    };

    static void showLibrary() {
        System.out.println("\n--- Song Library ---");
        for (Song s : library) s.print();
    }

    // ===================== LINEAR SEARCH =====================
    static void search(String query) {
        query = query.toLowerCase();
        boolean found = false;
        for (Song s : library) {
            if (s.title.toLowerCase().contains(query) || s.artist.toLowerCase().contains(query)) {
                s.print();
                found = true;
            }
        }
        if (!found) System.out.println("  No match found.");
    }

    static Song findById(int id) {
        for (Song s : library) if (s.id == id) return s;
        return null;
    }

    // ===================== PLAYLIST (Doubly Linked List) =====================
    static class Node {
        Song song;
        Node prev, next;
        Node(Song song) { this.song = song; }
    }

    static class Playlist {
        Node head, tail, current;
        int size = 0;

        void add(Song s) {
            Node n = new Node(s);
            if (head == null) { head = tail = n; }
            else { tail.next = n; n.prev = tail; tail = n; }
            size++;
        }

        boolean remove(int id) {
            for (Node p = head; p != null; p = p.next) {
                if (p.song.id == id) {
                    if (p.prev != null) p.prev.next = p.next; else head = p.next;
                    if (p.next != null) p.next.prev = p.prev; else tail = p.prev;
                    if (current == p) current = p.next;
                    size--;
                    return true;
                }
            }
            return false;
        }

        boolean contains(int id) {
            for (Node p = head; p != null; p = p.next) if (p.song.id == id) return true;
            return false;
        }

        void setCurrent(int id) {
            for (Node p = head; p != null; p = p.next) if (p.song.id == id) current = p;
        }

        // Recursion: total duration of all songs
        int totalDuration(Node p) {
            if (p == null) return 0;
            return p.song.duration + totalDuration(p.next);
        }

        void show() {
            System.out.println("\n--- Playlist (" + size + " songs, total "
                    + formatTime(totalDuration(head)) + ") ---");
            if (head == null) System.out.println("  (empty)");
            for (Node p = head; p != null; p = p.next) {
                System.out.print(p == current ? "> " : "  ");
                p.song.print();
            }
        }

        // Sort: copy list to array -> merge sort -> rebuild list
        void sort(boolean byTitle) {
            if (size < 2) return;
            Song[] arr = new Song[size];
            int i = 0;
            for (Node p = head; p != null; p = p.next) arr[i++] = p.song;
            int currentId = (current != null) ? current.song.id : -1;

            mergeSort(arr, 0, arr.length - 1, byTitle);

            head = tail = current = null;
            size = 0;
            for (Song s : arr) add(s);
            if (currentId != -1) setCurrent(currentId);
        }
    }

    // ===================== MERGE SORT =====================
    static boolean isBefore(Song a, Song b, boolean byTitle) {
        return byTitle ? a.title.compareToIgnoreCase(b.title) < 0 : a.duration < b.duration;
    }

    static void mergeSort(Song[] a, int left, int right, boolean byTitle) {
        if (left >= right) return;
        int mid = (left + right) / 2;
        mergeSort(a, left, mid, byTitle);
        mergeSort(a, mid + 1, right, byTitle);
        merge(a, left, mid, right, byTitle);
    }

    static void merge(Song[] a, int left, int mid, int right, boolean byTitle) {
        Song[] temp = new Song[right - left + 1];
        int i = left, j = mid + 1, k = 0;
        while (i <= mid && j <= right)
            temp[k++] = isBefore(a[j], a[i], byTitle) ? a[j++] : a[i++];
        while (i <= mid) temp[k++] = a[i++];
        while (j <= right) temp[k++] = a[j++];
        for (k = 0; k < temp.length; k++) a[left + k] = temp[k];
    }

    // ===================== STACK + QUEUE (Linked List based) =====================
    static class SNode {
        Song song;
        SNode next;
        SNode(Song song) { this.song = song; }
    }

    // Stack: Last In First Out -> play history
    static class HistoryStack {
        SNode top;

        void push(Song s) {
            SNode n = new SNode(s);
            n.next = top;
            top = n;
        }

        Song pop() {if (top == null) return null;
            Song s = top.song;
            top = top.next;
            return s;
        }

        void show() {
            System.out.println("\n--- Play History (latest first) ---");
            if (top == null) System.out.println("  (empty)");
            for (SNode p = top; p != null; p = p.next) p.song.print();
        }
    }

    // Queue: First In First Out -> up next
    static class UpNextQueue {
        SNode front, rear;

        void enqueue(Song s) {
            SNode n = new SNode(s);
            if (rear == null) front = rear = n;
            else { rear.next = n; rear = n; }
        }

        Song dequeue() {
            if (front == null) return null;
            Song s = front.song;
            front = front.next;
            if (front == null) rear = null;
            return s;
        }

        void show() {
            System.out.println("\n--- Up Next ---");
            if (front == null) System.out.println("  (queue empty)");
            for (SNode p = front; p != null; p = p.next) p.song.print();
        }
    }

    // ===================== PLAYER LOGIC =====================
    static Playlist playlist = new Playlist();
    static HistoryStack history = new HistoryStack();
    static UpNextQueue upNext = new UpNextQueue();
    static Song nowPlaying = null;

    static void play(Song s) {
        if (nowPlaying != null) history.push(nowPlaying);   // save to history stack
        nowPlaying = s;
        System.out.println("\n  Now playing: " + s.title + " - " + s.artist);
    }

    static void next() {
        Song queued = upNext.dequeue();                      // queue has priority
        if (queued != null) { play(queued); return; }
        if (playlist.current != null && playlist.current.next != null) {
            playlist.current = playlist.current.next;
            play(playlist.current.song);
        } else {
            System.out.println("  End of playlist.");
        }
    }

    static void previous() {
        Song s = history.pop();                              // pop from history stack
        if (s == null) { System.out.println("  No previous song."); return; }
        nowPlaying = s;
        playlist.setCurrent(s.id);
        System.out.println("\n  Back to: " + s.title + " - " + s.artist);
    }

    // ===================== MENU =====================
    static Scanner sc = new Scanner(System.in);

    static int readInt(String msg) {
        while (true) {
            System.out.print(msg);
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("  Please enter a number."); }
        }
    }

    static void menu() {
        System.out.println("\n======= MUSIC PLAYER =======");
        System.out.println(" 1. Show song library");
        System.out.println(" 2. Search song");
        System.out.println(" 3. Add song to playlist");
        System.out.println(" 4. Remove song from playlist");
        System.out.println(" 5. Show playlist");
        System.out.println(" 6. Sort playlist (merge sort)");
        System.out.println(" 7. Play playlist");
        System.out.println(" 8. Next song");
        System.out.println(" 9. Previous song");
        System.out.println("10. Add song to Up Next queue");
        System.out.println("11. Show Up Next queue");
        System.out.println("12. Show play history");
        System.out.println(" 0. Exit");
    }

    public static void main(String[] args) {
        System.out.println("Welcome to the DSA Music Player!");
        int choice;
        do {
            menu();
            choice = readInt("Choose: ");
            switch (choice) {
                case 1: showLibrary(); break;
                case 2:
                    System.out.print("  Search: ");
                    search(sc.nextLine());
                    break;
                case 3: {
                    Song s = findById(readInt("  Song ID: "));
                    if (s == null) System.out.println("  Song not found.");
                    else if (playlist.contains(s.id)) System.out.println("  Already in playlist.");
                    else { playlist.add(s); System.out.println("  Added: " + s.title); }
                    break;
                }
                case 4:
                    System.out.println(playlist.remove(readInt("  Song ID: ")) ? "  Removed." : "  Not in playlist.");
                    break;
                case 5: playlist.show(); break;
                case 6:
                    playlist.sort(readInt("  Sort by 1.Title 2.Duration: ") == 1);
                    playlist.show();
                    break;
                case 7:
                    if (playlist.head == null) System.out.println("  Playlist is empty.");
                    else { playlist.current = playlist.head; play(playlist.current.song); }
                    break;
                case 8: next(); break;
                case 9: previous(); break;
                case 10: {
                    Song s = findById(readInt("  Song ID: "));
                    if (s == null) System.out.println("  Song not found.");
                    else { upNext.enqueue(s); System.out.println("  Queued: " + s.title); }
                    break;
                }
                case 11: upNext.show(); break;
                case 12: history.show(); break;
                case 0: System.out.println("Goodbye!"); break;
                default: System.out.println("  Invalid option.");
            }
        } while (choice != 0);
    }
}