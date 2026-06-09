package de.hsos.swa.Journals.boundary.web.adapter;

import java.time.LocalDate;

import org.jboss.resteasy.reactive.RestForm;

/**
 * @author Zülal Bilgin
 */

public class JournalForm {

    @RestForm("name")
    public String name;

    @RestForm("start_date")
    public LocalDate start_date;

    @RestForm("end_date")
    public LocalDate end_date;

    



}

/*Quelle:
https://quarkus.io/guides/rest 9.02.26 18:44
*/