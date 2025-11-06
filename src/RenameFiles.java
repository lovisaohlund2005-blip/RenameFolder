import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Scanner;

public class RenameFiles {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter folder path: ");
        String folderPath = scanner.nextLine().trim();
        System.out.println("Select naming style:");
        System.out.println("1. PascalCase");
        System.out.println("2. camelCase");
        System.out.println("3. kebab-case");
        System.out.println("4. snake_case");
        System.out.print("Enter choice (1-4): ");
        int choice = scanner.nextInt();
        scanner.close();

        File root = new File(folderPath);
        if (!root.exists() || !root.isDirectory()) {
            System.err.println("Invalid folder path.");
            return;
        }

        NamingStyle style;
        switch (choice) {
            case 1 -> style = NamingStyle.PASCAL;
            case 2 -> style = NamingStyle.CAMEL;
            case 3 -> style = NamingStyle.KEBAB;
            case 4 -> style = NamingStyle.SNAKE;
            default -> {
                System.err.println("Invalid choice.");
                return;
            }
        }

        renameRecursively(root, style);
        System.out.println("Renaming completed.");
    }

    private static void renameRecursively(File dir, NamingStyle style) {
        File[] files = dir.listFiles();
        if (files == null) return;

        // Rename subfolders and files recursively first
        for (File file : files) {
            if (file.isDirectory()) {
                renameRecursively(file, style);
            }
        }

        // Then rename current directory contents
        for (File file : files) {
            String newName = convertName(file.getName(), style);
            if (!file.getName().equals(newName)) {
                Path source = file.toPath();
                Path target = source.resolveSibling(newName);
                try {
                    Files.move(source, target, StandardCopyOption.ATOMIC_MOVE);
                } catch (Exception e) {
                    System.err.println("Failed to rename: " + source + " -> " + newName);
                }
            }
        }
    }

    private static String convertName(String name, NamingStyle style) {
        int dotIndex = name.lastIndexOf('.');
        String base = (dotIndex > 0) ? name.substring(0, dotIndex) : name;
        String ext = (dotIndex > 0) ? name.substring(dotIndex) : "";

        String[] parts = base.split("[\\s_\\-]+");
        if (parts.length == 0) return name;

        StringBuilder sb = new StringBuilder();
        switch (style) {
            case PASCAL -> {
                for (String part : parts) sb.append(capitalize(part));
            }
            case CAMEL -> {
                sb.append(parts[0].toLowerCase());
                for (int i = 1; i < parts.length; i++) sb.append(capitalize(parts[i]));
            }
            case KEBAB -> {
                for (int i = 0; i < parts.length; i++) {
                    if (i > 0) sb.append("-");
                    sb.append(parts[i].toLowerCase());
                }
            }
            case SNAKE -> {
                for (int i = 0; i < parts.length; i++) {
                    if (i > 0) sb.append("_");
                    sb.append(parts[i].toLowerCase());
                }
            }
        }

        return sb.toString() + ext;
    }

    private static String capitalize(String s) {
        if (s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    private enum NamingStyle { PASCAL, CAMEL, KEBAB, SNAKE }
}

