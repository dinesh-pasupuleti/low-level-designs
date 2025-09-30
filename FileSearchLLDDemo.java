/* 
LLD - Design Unix File Search API to search file with different arguments as "extension", "name", "size" ...
The design should be maintainable to add new contraints

Follow up: How would you handle if some contraints should support AND, OR conditionals.

Requirements:
linux find command as api
support finding files by extension, name, size

example:
find all file > 5mb
find all txt 

*/

import java.util.*;

interface FSNode {
    String name();
    boolean isDirectory();
    List<FSNode> children();
}

class FileNode implements FSNode{
    private String name;
    private String extension;
    private int bytes;
    
    public FileNode(String name, String extension, Integer bytes){
        this.name = name;
        this.extension = extension;
        this.bytes = bytes;
    }
    
    public int sizeBytes(){
        return this.bytes;
    }
    
    public String extension(){
        return this.extension;
    }
    
    @Override
    public String name(){
        return this.name;
    }
    
    @Override
    public boolean isDirectory(){
        return false;
    }
    
    @Override
    public List<FSNode> children(){
        return Collections.emptyList();
    }
}

class DirNode implements FSNode{
    private String name;
    private List<FSNode> children = new ArrayList<>();
    
    public DirNode(String name){
        this.name = name;
    }
    
    public DirNode add(FSNode child){
        this.children.add(child);
        return this;
    }
    
    @Override
    public String name(){
        return this.name;
    }
    
    @Override
    public boolean isDirectory(){
        return true;
    }
    
    @Override
    public List<FSNode> children(){
        return children;
    }
}

interface Filter{
    boolean apply(FileNode file);
}

class MinSizeFilter implements Filter{
    private int minSize;
    
    public MinSizeFilter(int size){
        this.minSize = size;
    }
    
    @Override
    public boolean apply(FileNode file){
        return file.sizeBytes() >= minSize;
    }
}

class ExtensionFilter implements Filter{
    private String type;
    
    public ExtensionFilter(String type){
        this.type = type;
    }
    
    @Override
    public boolean apply(FileNode file){
        return type.equals(file.extension());
    }
}


class NameFilter implements Filter{
    private String filterName;
    
    public NameFilter(String filterName){
        this.filterName = filterName;
    }
    
    @Override
    public boolean apply(FileNode file){
        return file.name().contains(filterName);
    }
}

class ANDFilter implements Filter{
    private List<Filter> filters = new ArrayList<>();;
    
    public ANDFilter add(Filter f) {            
        filters.add(f);
        return this;
    }
    
    
    @Override
    public boolean apply(FileNode file){
        for(Filter fl : filters){
            if(!fl.apply(file)){
                return false;
            }
        }
        return true;
    }
}

class ORFilter implements Filter{
    private List<Filter> filters = new ArrayList<>();;
    
    public ORFilter add(Filter f) {            
        filters.add(f);
        return this;
    }
    
    @Override
    public boolean apply(FileNode file){
        for(Filter fl : filters){
            if(fl.apply(file)){
                return true;
            }
        }
        return false;
    }
}


class FileSystemSearch{
    public List<FileNode> search(FSNode root, Filter filter){
        List<FileNode> res = new ArrayList<>();
        dfs(root, filter, res);
        return res;
    }
    
    private void dfs(FSNode node, Filter f, List<FileNode> res){
        if(node.isDirectory()){
            for(FSNode it : node.children()){
                dfs(it, f, res);
            }
        } else {
            FileNode file = (FileNode) node;
            if(f.apply(file)){
                res.add(file);
            }
        }
    }
}


public class FileSearchLLDDemo {
    
  static void printNames(String label, List<FileNode> files) {
    System.out.println(label + files.stream()
            .map(FileNode::name)
            .toList());
    }

  public static void main(String args[]) {
    DirNode root = new DirNode("root")
            .add(new FileNode("report", "txt", 300))
            .add(new FileNode("photo", "jpg", 2_000_000))
            .add(new DirNode("docs")
                    .add(new FileNode("root_300", "log", 300))
                    .add(new FileNode("notes", "txt", 1_200))
                    .add(new FileNode("design_spec", "pdf", 50_000)))
            .add(new DirNode("images")
                    .add(new FileNode("wallpaper", "png", 5_000_000))
                    .add(new FileNode("icon", "png", 4_000)));

    FileSystemSearch fs = new FileSystemSearch();
    
    // 1) Single filter: extension = "txt"
    List<FileNode> txt = fs.search(root, new ExtensionFilter("txt"));
    printNames("TXT files: ", txt);
    
    // 2) Single filter: name contains "root"
    List<FileNode> nameRoot = fs.search(root, new NameFilter("root"));
    printNames("Name contains 'root': ", nameRoot);

    // 3) Single filter: size >= 1MB
    List<FileNode> big  = fs.search(root, new MinSizeFilter(1_000_000));
    printNames("Size >= 1MB: ", big);
    
    // 4) AND: (ext=txt AND name contains 'note')
    Filter and = new ANDFilter()
        .add(new ExtensionFilter("txt"))
        .add(new MinSizeFilter(300));
    printNames("AND (txt AND 'note'): ", fs.search(root, and));
    
    // 5) OR: (ext=txt OR size>=1MB)
    Filter or = new ORFilter()
        .add(new ExtensionFilter("txt"))
        .add(new MinSizeFilter(1_000_000));
    printNames("OR (txt OR >=1MB): ", fs.search(root, or));
    
  }
  
}














