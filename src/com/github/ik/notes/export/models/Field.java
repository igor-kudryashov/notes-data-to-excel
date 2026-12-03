package com.github.ik.notes.export.models;

/**
 * Created by Igor Kudryashov on 01.09.2016.
 */

import javax.xml.bind.annotation.*;

public class Field implements Comparable<Field>{
    private int position = 0;
    private String title;
    private String value;

    public int getPosition() {
        return position;
    }

    @XmlAttribute(required = false)
    public void setPosition(int position) {
        this.position = position;
    }

    public String getTitle() {
        return title;
    }

    @XmlElement
    public void setTitle(String title) {
        this.title = title;
    }

    public String getValue() {
        return value;
    }

    @XmlElement
    public void setValue(String value) {
        this.value = value;
    }

    @Override
	public int compareTo(Field o) {
		return position - o.getPosition();
	}

}
