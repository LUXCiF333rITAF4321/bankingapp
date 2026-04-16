package com.banking.model;

public class Title {

    private int    id;
    private String code;
    private String label;

    public Title(int id, String code, String label) {
        this.id    = id;
        this.code  = code;
        this.label = label;
    }

    public int    getId()    { return id; }
    public String getCode()  { return code; }
    public String getLabel() { return label; }

    @Override
    public String toString() {
        return "Title{id=" + id + ", code='" + code + "', label='" + label + "'}";
    }
}