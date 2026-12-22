package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BindingErrorsResponseTest {

    @Test
    void shouldHandleConstructorsAddErrorsJsonAndToString() {
        BindingErrorsResponse onlyBodyId = new BindingErrorsResponse(5);
        assertTrue(onlyBodyId.toString().contains("must not be specified"));
        assertFalse(onlyBodyId.toJSON().isBlank());

        BindingErrorsResponse mismatchIds = new BindingErrorsResponse(1, 2);
        assertTrue(mismatchIds.toString().contains("does not match pathId: 1"));

        BindingErrorsResponse matchingIds = new BindingErrorsResponse(3, 3);
        assertTrue(matchingIds.toString().contains("[]"));

        BindingErrorsResponse defaultResp = new BindingErrorsResponse();
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult("owner", "owner");
        bindingResult.addError(new FieldError("owner", "firstName", null, false, null, null, "must not be blank"));
        defaultResp.addAllErrors(bindingResult);

        String json = defaultResp.toJSON();
        assertNotNull(json);
        assertTrue(json.contains("firstName"));
        assertTrue(defaultResp.toString().contains("BindingErrorsResponse"));
    }
}
