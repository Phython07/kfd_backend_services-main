package za.co.cyber.systems.food.ordering.foodorderingservice.model;

import java.io.InputStream;

public class Video {
    private String title;
    private InputStream inputStream;

    public Video() {
    }

    public Video(String title, InputStream inputStream) {
        this.title = title;
        this.inputStream = inputStream;
    }

    public Video(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public InputStream getInputStream() {
        return inputStream;
    }

    public void setInputStream(InputStream inputStream) {
        this.inputStream = inputStream;
    }
}
