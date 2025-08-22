package com.spark.myrecyclerview1;


public class item {
    private String name;
    private String email;
    private int imageResId; // For storing image resource ID

    // Required empty constructor for Firebase
    public item(String id, String info, String date) {
    }

    public item(String name, String email, int imageResId) {
        this.name = name;
        this.email = email;
        this.imageResId = imageResId;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public int getImageResId() {
        return imageResId;
    }

    // For RecyclerView compatibility
    public int getImage() {
        return imageResId; // ✅ FIXED — return actual image resource ID
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setImageResId(int imageResId) {
        this.imageResId = imageResId;
    }

    public int getImg() {
        return 0 ;
    }

    public String getInfo() {

return String.valueOf(0);
    }

    public String getDate() {
        return null;
    }
}
