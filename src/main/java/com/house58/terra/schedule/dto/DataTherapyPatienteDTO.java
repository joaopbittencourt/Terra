package com.house58.terra.schedule.dto;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public record DataTherapyPatienteDTO(String therapist, String therapy, String sessionList ) {


    public String getTherapy() {
        return therapy;
    }

    public void setTherapy(String therapy) {
        therapy = therapy;
    }

    public String getTherapist() {
        return therapist;
    }

    public void setTherapist(String therapist) {
        therapist = therapist;
    }


    public List<String> getSessionArrayList() {
        return  new ArrayList<String>(Arrays.asList(sessionList.split(";")));
    }

}
