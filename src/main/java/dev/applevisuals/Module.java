package dev.applevisuals;

public class Module {
    public final String name, desc, category;
    public boolean on, held;
    public int key = -1;
    public float anim;
    Module(String category, String name, String desc, boolean on, int key) {
        this.category = category; this.name = name; this.desc = desc; this.on = on; this.key = key;
    }
}
