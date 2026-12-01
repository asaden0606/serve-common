package net.funbari.common.news.model;

import java.util.ArrayList;
import java.util.List;

public class NewsTopResponse {
    private List<NewsTopResponse_Category> crons = new ArrayList<>();
    private List<String> favorites = new ArrayList<>();

    public List<NewsTopResponse_Category> getCrons() {
        return crons;
    }

    public void setCrons(List<NewsTopResponse_Category> crons) {
        this.crons = crons;
    }

    public List<String> getFavorites() {
        return favorites;
    }

    public void setFavorites(List<String> favorites) {
        this.favorites = favorites;
    }

    public void add(NewsTopResponse_Category item) {
        this.crons.add(item);
    }

    public void addCategory(NewsTopResponse_Category item) {
        this.crons.add(item);
    }
}
