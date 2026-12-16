package com.shulv.record;

public class CurrentSessionResponse {

    public boolean ongoing;
    public RecordResponse record;

    public static CurrentSessionResponse idle() {
        CurrentSessionResponse response = new CurrentSessionResponse();
        response.ongoing = false;
        return response;
    }

    public static CurrentSessionResponse ongoing(RecordResponse record) {
        CurrentSessionResponse response = new CurrentSessionResponse();
        response.ongoing = true;
        response.record = record;
        return response;
    }
}
