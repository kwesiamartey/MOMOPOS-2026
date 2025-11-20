package com.payswitch.momopos.bean;

public class GoodBean{
    private int img;
    private String name;
    private String price;
    private String introdection;
    private int amount;
    private String specialPrice;
    private int hasSpecialPrice;
    private int hasFullReduction;
    private int type;
    private int selectCount;


    public int getHasFullReduction() {
        return hasFullReduction;
    }

    public void setHasFullReduction(int hasFullReduction) {
        this.hasFullReduction = hasFullReduction;
    }

    public int getHasSpecialPrice() {
        return hasSpecialPrice;
    }

    public void setHasSpecialPrice(int hasSpecialPrice) {
        this.hasSpecialPrice = hasSpecialPrice;
    }
    public int getImg() {
        return img;
    }

    public void setImg(int img) {
        this.img = img;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getIntrodection() {
        return introdection;
    }

    public void setIntrodection(String introdection) {
        this.introdection = introdection;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getSpecialPrice() {
        return specialPrice;
    }

    public void setSpecialPrice(String specialPrice) {
        this.specialPrice = specialPrice;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getSelectCount() {
        return selectCount;
    }

    public void setSelectCount(int selectCount) {
        this.selectCount = selectCount;
    }
}
