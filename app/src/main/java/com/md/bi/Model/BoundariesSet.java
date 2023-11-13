package com.md.bi.Model;

import java.io.Serializable;
import java.util.List;

public class BoundariesSet implements Serializable {

    List<Coordinates> Coordinates;

    public List<Coordinates> getCoordinates() {
        return Coordinates;
    }

    public void setCoordinates(List<Coordinates> coordinates) {
        Coordinates = coordinates;
    }
}
