package edu.charlotte.WishListApp.models;

import java.util.ArrayList;

public class GiftList {

    public String docId;

    public String name;
    public String owner;
    public ArrayList<String> tags;

    public double totalCost;
    public double pledgedAmount;
    public int itemCount;

    public GiftList(){}

    public GiftList(String name, String owner, ArrayList<String> tags,
                    double totalCost, int itemCount) {
        this.name = name;
        this.owner = owner;
        this.tags = tags;
        this.totalCost = totalCost;
        this.itemCount = itemCount;
        this.pledgedAmount = 0.0;
    }

    public void addPledgedAmount(double amount){
        this.pledgedAmount += amount;
    }
    public void removePledgedAmount(double amount){
        this.pledgedAmount -= amount;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public ArrayList<String> getTags() {
        return tags;
    }

    public void setTags(ArrayList<String> tags) {
        this.tags = tags;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    public double getPledgedAmount() {
        return pledgedAmount;
    }

    public void setPledgedAmount(double pledgedAmount) {
        this.pledgedAmount = pledgedAmount;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    public String getDocId() {
        return docId;
    }

    public void setDocId(String docId) {
        this.docId = docId;
    }
}




