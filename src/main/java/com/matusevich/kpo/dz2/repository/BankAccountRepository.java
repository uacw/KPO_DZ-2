package com.matusevich.kpo.dz2.repository;

import com.matusevich.kpo.dz2.domain.BankAccount;

public interface BankAccountRepository extends Repository<BankAccount, Long> {
    // В будущем тут может появиться, например, поиск по имени
    // Optional<BankAccount> findByName(String name);
}