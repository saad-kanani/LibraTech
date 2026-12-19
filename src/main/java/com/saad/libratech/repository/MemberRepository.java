package com.saad.libratech.repository;

import com.saad.libratech.model.Member;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends CrudRepository<Member, String> {
    Optional<Member> findByEmail(String email);

    Optional<Member> findByPhone(String phone);

    List<Member> findActiveMembers();

}
