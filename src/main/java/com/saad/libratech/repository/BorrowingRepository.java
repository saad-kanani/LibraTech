package com.saad.libratech.repository;

import com.saad.libratech.model.Borrowing;

import java.util.List;

public interface BorrowingRepository extends CrudRepository<Borrowing, String> {
    List<Borrowing> findByMemberId(String memberId);

    List<Borrowing> findByBookId(String bookId);

    List<Borrowing> findActiveBorrowings();

    List<Borrowing> findOverdueBorrowings();

}
