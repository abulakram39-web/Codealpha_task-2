package Service;


import Model.User;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

    public class Persistence {
        private static final String DATA_DIR = "data";
        private static final String USER_FILE_PREFIX = "user_";

        public static void ensureDataDirExists() {
            Path p = Path.of(DATA_DIR);
            if (!Files.exists(p)) {
                try { Files.createDirectories(p); } catch (IOException e) { e.printStackTrace(); }
            }
        }

        public static void saveUser(User user) {
            ensureDataDirExists();
            String filename = DATA_DIR + "/" + USER_FILE_PREFIX + user.getUsername() + ".ser";
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
                oos.writeObject(user);
            } catch (IOException e) {
                System.err.println("Failed to save user: " + e.getMessage());
            }
        }

        public static User loadUser(String username) {
            String filename = DATA_DIR + "/" + USER_FILE_PREFIX + username + ".ser";
            File f = new File(filename);
            if (!f.exists()) return null;
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
                Object obj = ois.readObject();
                if (obj instanceof User) return (User) obj;
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Failed to load user: " + e.getMessage());
            }
            return null;
        }
    }
