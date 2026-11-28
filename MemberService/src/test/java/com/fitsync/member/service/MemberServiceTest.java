
package com.fitsync.member.service;

import com.fitsync.member.entity.Member;
import com.fitsync.member.repository.MemberRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberService memberService;

    private Member member;

    @BeforeEach
    void setUp() {
        member = new Member();
        member.setUserId(1L);
        member.setName("Pragna");
        member.setEmail("pragna@gmail.com");
    }

    @Test
    void createMemberSuccess() {
        when(memberRepository.save(member)).thenReturn(member);

        Member result = memberService.createMember(member);

        assertNotNull(result);
        assertEquals("Pragna", result.getName());
        verify(memberRepository).save(member);
    }

    @Test
    void getAllMembersSuccess() {
        when(memberRepository.findAll())
                .thenReturn(List.of(member));

        List<Member> result = memberService.getAllMembers();

        assertEquals(1, result.size());
        assertEquals("Pragna", result.get(0).getName());
    }

    @Test
    void getMemberByIdSuccess() {
        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        Member result = memberService.getMemberById(1L);

        assertNotNull(result);
        assertEquals("Pragna", result.getName());
        assertEquals(1L, result.getUserId());

        verify(memberRepository).findById(1L);
    }

    @Test
    void getMemberByIdNotFound() {
        when(memberRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> memberService.getMemberById(999L)
        );

        assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    void updateMemberSuccess() {
        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        when(memberRepository.save(any(Member.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Member updated = new Member();
        updated.setName("Updated Name");
        updated.setEmail("updated@gmail.com");

        Member result = memberService.updateMember(1L, updated);

        assertEquals("Updated Name", result.getName());
        assertEquals("updated@gmail.com", result.getEmail());

        verify(memberRepository).save(member);
    }
    @Test
    void deleteMemberSuccess() {

        when(memberRepository.existsById(1L))
                .thenReturn(true);

        assertDoesNotThrow(
                () -> memberService.deleteMember(1L)
        );

        verify(memberRepository).existsById(1L);
        verify(memberRepository).deleteById(1L);
    }
    
}
