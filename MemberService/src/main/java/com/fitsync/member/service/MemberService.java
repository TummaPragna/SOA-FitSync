
package com.fitsync.member.service;

import com.fitsync.member.entity.Member;
import com.fitsync.member.repository.MemberRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public Member createMember(Member member) {
        return memberRepository.save(member);
    }

    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    public Member getMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Member not found"
                    )
                );
    }

    public Member getMemberByUserId(Long userId) {
        return memberRepository.findByUserId(userId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Member not found"
                    )
                );
    }

    public Member updateMember(Long id, Member updatedMember) {

        Member member = getMemberById(id);

        member.setName(updatedMember.getName());
        member.setEmail(updatedMember.getEmail());
        member.setPhone(updatedMember.getPhone());
        member.setGender(updatedMember.getGender());
        member.setAge(updatedMember.getAge());
        member.setFitnessGoal(updatedMember.getFitnessGoal());

        return memberRepository.save(member);
    }

    public void deleteMember(Long id) {

        if (!memberRepository.existsById(id)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Member not found"
            );
        }

        memberRepository.deleteById(id);
    }
}
