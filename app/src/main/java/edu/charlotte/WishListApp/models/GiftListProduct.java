package edu.charlotte.WishListApp.models;

public class GiftListProduct {
    public String name;
    public double price;
    public String imageUrl;

    public boolean pledged;
    public String pledgedByUid;
    public String pledgedByName;

    public String docId;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isPledged() {
        return pledged;
    }

    public void setPledged(boolean pledged) {
        this.pledged = pledged;
    }

    public String getPledgedByUid() {
        return pledgedByUid;
    }

    public void setPledgedByUid(String pledgedByUid) {
        this.pledgedByUid = pledgedByUid;
    }

    public String getPledgedByName() {
        return pledgedByName;
    }

    public void setPledgedByName(String pledgedByName) {
        this.pledgedByName = pledgedByName;
    }

    public String getDocId() {
        return docId;
    }

    public void setDocId(String docId) {
        this.docId = docId;
    }

    public GiftListProduct(){}

    public GiftListProduct(String name, double price, String imageUrl){
        this.name = name;
        this.price = price;
        this.imageUrl = imageUrl;

        this.pledged = false;
        this.pledgedByUid = null;
        this.pledgedByName = null;
    }
}

