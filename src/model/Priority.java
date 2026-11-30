package model;
public class Priority
{
    private String name;
    private int level;
    public Priority(String name, int level)
    {
        this.name = name;
        this.level = level;
    }
    public String getname() {
        return name;
    }
    public void setname(String name) {
        this.name = name;
    }
    public int getlevel() {
        return level;
    }
    public void setlevel(int level) {
        this.level = level;
    }
    @Override
    public String toString() {
        return name;
    }
}