package bg.tues.paytues.service;

import bg.tues.paytues.domain.Iban;

public interface IbanGenerator {

    Iban next();
}
