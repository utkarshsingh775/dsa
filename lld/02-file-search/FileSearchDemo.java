import java.util.*;

// 1. File: one class for both file and folder (Composite)
class File {
    String name;
    String extension;
    int sizeMB;
    boolean isDirectory;
    List<File> children = new ArrayList<>();

    // file
    File(String name, String extension, int sizeMB) {
        this.name = name;
        this.extension = extension;
        this.sizeMB = sizeMB;
        this.isDirectory = false;
    }

    // folder
    File(String name) {
        this.name = name;
        this.isDirectory = true;
    }

    File add(File child) {
        children.add(child);
        return this;
    }
}

// 2. Filter interface
interface Filter {
    boolean apply(File f);
}

// 3. Basic filters
class ExtensionFilter implements Filter {
    String ext;

    ExtensionFilter(String ext) {
        this.ext = ext;
    }

    public boolean apply(File f) {
        return f.extension.equals(ext);
    }
}

class MinSizeFilter implements Filter {
    int minSize;

    MinSizeFilter(int minSize) {
        this.minSize = minSize;
    }

    public boolean apply(File f) {
        return f.sizeMB > minSize;
    }
}

class NameFilter implements Filter {
    String keyword;

    NameFilter(String keyword) {
        this.keyword = keyword;
    }

    public boolean apply(File f) {
        return f.name.contains(keyword);
    }
}

// 4. Combine filters: AND / OR
class AndFilter implements Filter {
    List<Filter> filters;

    AndFilter(Filter... filters) {
        this.filters = Arrays.asList(filters);
    }

    public boolean apply(File f) {
        for (Filter x : filters) {
            if (!x.apply(f)) {
                return false;
            }
        }
        return true;
    }
}

class OrFilter implements Filter {
    List<Filter> filters;

    OrFilter(Filter... filters) {
        this.filters = Arrays.asList(filters);
    }

    public boolean apply(File f) {
        for (Filter x : filters) {
            if (x.apply(f)) {
                return true;
            }
        }
        return false;
    }
}

// 5. FileSearcher: DFS over the tree
class FileSearcher {
    List<File> search(File root, Filter filter) {
        List<File> result = new ArrayList<>();
        dfs(root, filter, result);
        return result;
    }

    private void dfs(File cur, Filter filter, List<File> result) {
        if (cur.isDirectory) {
            for (File child : cur.children) {
                dfs(child, filter, result);
            }
            return;
        }
        if (filter.apply(cur)) {
            result.add(cur);
        }
    }
}

// Demo: input + output
public class FileSearchDemo {
    static void print(String query, List<File> files) {
        List<String> names = new ArrayList<>();
        for (File f : files) {
            names.add(f.name + " (" + f.sizeMB + "MB)");
        }
        System.out.println(query + " -> " + names);
    }

    public static void main(String[] args) {
        // Input tree:
        // root/
        //   docs/  resume.pdf 2MB, config.xml 8MB, notes.txt 1MB
        //   logs/  app.log 50MB, server.xml 3MB
        //   photo.jpg 6MB
        File docs = new File("docs")
                .add(new File("resume.pdf", "pdf", 2))
                .add(new File("config.xml", "xml", 8))
                .add(new File("notes.txt", "txt", 1));
        File logs = new File("logs")
                .add(new File("app.log", "log", 50))
                .add(new File("server.xml", "xml", 3));
        File root = new File("root")
                .add(docs)
                .add(logs)
                .add(new File("photo.jpg", "jpg", 6));

        FileSearcher searcher = new FileSearcher();

        print("Q1  ext = xml",
                searcher.search(root, new ExtensionFilter("xml")));

        print("Q2  size > 5MB",
                searcher.search(root, new MinSizeFilter(5)));

        print("Q3  size > 5MB AND ext = xml",
                searcher.search(root, new AndFilter(new MinSizeFilter(5), new ExtensionFilter("xml"))));

        print("Q4  ext = pdf OR size > 10MB",
                searcher.search(root, new OrFilter(new ExtensionFilter("pdf"), new MinSizeFilter(10))));

        print("Q5  name has 'server' AND ext = xml",
                searcher.search(root, new AndFilter(new NameFilter("server"), new ExtensionFilter("xml"))));

        print("Q6  ext = mp4",
                searcher.search(root, new ExtensionFilter("mp4")));
    }
}
