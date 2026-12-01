package net.funbari.common.mail;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

import javax.mail.Address;
import javax.mail.internet.InternetAddress;

public class JavaMail {
    private Address from = null;
    private final List<Address> to = new ArrayList<>();
    private final List<Address> cc = new ArrayList<>();
    private final List<Address> bcc = new ArrayList<>();
    private String subject = "";
    private String message = "";
    private boolean isHtmlProtocol = false;

    public boolean isHtmlProtocol() {
        return isHtmlProtocol;
    }

    public void setHtmlProtocol(boolean isHtmlProtocol) {
        this.isHtmlProtocol = isHtmlProtocol;
    }

    public void addTo(String address, String name) throws UnsupportedEncodingException {
        to.add(new InternetAddress(address, name, "iso-2022-jp"));
    }

    public int getToLength() {
        return this.to.size();
    }

    public void addCc(String address, String name) throws UnsupportedEncodingException {
        cc.add(new InternetAddress(address, name, "iso-2022-jp"));
    }

    public Address[] getToArray() {
        return this.to.toArray(Address[]::new);
    }

    public Address[] getCcArray() {
        return this.cc.toArray(Address[]::new);
    }

    public Address[] getBccArray() {
        return this.bcc.toArray(Address[]::new);
    }

    public void addBcc(String address, String name) throws UnsupportedEncodingException {
        bcc.add(new InternetAddress(address, name, "iso-2022-jp"));
    }

    public Address getFrom() {
        return from;
    }

    public void setFrom(String address, String name) throws UnsupportedEncodingException {
        this.from = new InternetAddress(address, name, "iso-2022-jp");
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
