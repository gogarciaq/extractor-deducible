
package com.rimac.deducible.model;

import java.util.List;

public class Response {

    private List<Deducible> payload;

    public List<Deducible> getPayload() {
        return payload;
    }

    public void setPayload(List<Deducible> payload) {
        this.payload = payload;
    }
}
