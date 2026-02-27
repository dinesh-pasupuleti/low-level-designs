

/*

Playlist 

Design and implement a playlist of a user’s most recently played songs on Amazon music. It should support the following operations: getSong and addSong.

getSong – user should be able to search and get the song from the playlist if the song exists.

addSong – add the song into the playlist if the song is not already present.



*/


import java.util.*;

import java.util.*;

// ---- Song ----
class Song {
    private final String name;
    private final int size;

    public Song(String name, int size) {
        this.name = name;
        this.size = size;
    }
    public String getName() { return name; }
    public int getSize()   { return size; }

}

// ---- Playlist ----

class Playlist {
    private final String name;
    private final Map<String, Song> songs = new HashMap<>();

    public Playlist(String name) {
        this.name = name;
    }
    
    public void add(Song song) {
        if(!songs.containsKey(song.getName())){
            songs.put(song.getName(), song);
        }
    }

    public boolean contains(String songName) {
        return songs.containsKey(songName);
    }

    public String getName() {
        return name;
    }
}

// ---- MusicPlayer (Singleton) ----
class MusicPlayer {
    private static final MusicPlayer INSTANCE = new MusicPlayer();
    private MusicPlayer() {}
    public static MusicPlayer getInstance() { return INSTANCE; }

    public void addSong(Playlist playlist, Song song) {
        playlist.add(song);
    }

    public boolean search(Playlist playlist, String songName) {
        return playlist.contains(songName);
    }
}

class RecentlyPlayedPlaylist {
    private final int capacity;
    private final LinkedHashMap<String, Song> recentSongs;

    public RecentlyPlayedPlaylist(int capacity) {
        this.capacity = capacity;
        // accessOrder = true ensures reordering when accessed
        this.recentSongs = new LinkedHashMap<>(capacity, 0.75f, true);
    }

    public void play(Song song) {
        // If song already exists, remove and reinsert to update order
        if (recentSongs.containsKey(song.getName())) {
            recentSongs.remove(song.getName());
        }
        // If full, remove the oldest entry
        if (recentSongs.size() == capacity) {
            String oldest = recentSongs.keySet().iterator().next();
            recentSongs.remove(oldest);
        }
        recentSongs.put(song.getName(), song);
    }

    public List<Song> getRecentlyPlayed() {
        // Most recent is last, so reverse order for output
        List<Song> list = new ArrayList<>(recentSongs.values());
        Collections.reverse(list);
        return list;
    }
}


// ---- Demo ----
public class Demo {
    public static void main(String[] args) {
        Playlist favs = new Playlist("favs");
        MusicPlayer mp = MusicPlayer.getInstance();

        mp.addSong(favs, new Song("perfect", 40));
        mp.addSong(favs, new Song("cold", 30));
        mp.addSong(favs, new Song("dead", 20));
        mp.addSong(favs, new Song("like you", 34));

        System.out.println(mp.search(favs, "dead"));     // true
        System.out.println(mp.search(favs, "me"));       // false
        System.out.println(mp.search(favs, "like you")); // true
    }
}


