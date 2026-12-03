package com.eilco.messagerie.services.implementations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.eilco.messagerie.exceptions.UserAlreadyInGroupException;
import com.eilco.messagerie.mappers.GroupMapper;
import com.eilco.messagerie.mappers.UserMapper;
import com.eilco.messagerie.models.request.GroupRequest;
import com.eilco.messagerie.models.response.GroupResponse;
import com.eilco.messagerie.repositories.GroupRepository;
import com.eilco.messagerie.repositories.UserRepository;
import com.eilco.messagerie.repositories.entities.Group;
import com.eilco.messagerie.repositories.entities.User;

@ExtendWith(MockitoExtension.class)
class GroupServiceTest {

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private UserRepository userRepository;

    private GroupServiceImpl groupService;

    @BeforeEach
    void setUp() {
        groupService = new GroupServiceImpl(groupRepository, userRepository, new GroupMapper(new UserMapper()));
    }

    @Test
    void createGroupAssignsAndPersistsCreator() {
        User creator = new User();
        creator.setUsername("alice");
        GroupRequest request = new GroupRequest();
        request.setName("Team");
        given(userRepository.findByUsername("alice")).willReturn(Optional.of(creator));
        given(groupRepository.save(any(Group.class))).willAnswer(invocation -> invocation.getArgument(0));

        GroupResponse response = groupService.createGroup(request, "alice");

        assertThat(response.getName()).isEqualTo("Team");
        ArgumentCaptor<Group> savedGroup = ArgumentCaptor.forClass(Group.class);
        verify(groupRepository).save(savedGroup.capture());
        assertThat(savedGroup.getValue().getCreator()).isSameAs(creator);
        assertThat(savedGroup.getValue().getName()).isEqualTo("Team");
        assertThat(creator.getGroup()).isSameAs(savedGroup.getValue());
        verify(userRepository).save(creator);
    }

    @Test
    void addMemberRejectsUserAlreadyInAGroup() {
        Group group = new Group();
        User user = new User();
        user.setGroup(new Group());
        given(groupRepository.findById(1L)).willReturn(Optional.of(group));
        given(userRepository.findByUsername("alice")).willReturn(Optional.of(user));

        assertThrows(UserAlreadyInGroupException.class, () -> groupService.addMember(1L, "alice"));
    }

    @Test
    void removeMemberClearsMembership() {
        Group group = new Group();
        group.setId(1L);
        User user = new User();
        user.setGroup(group);
        given(userRepository.findByUsername("alice")).willReturn(Optional.of(user));

        groupService.removeMember(1L, "alice");

        assertThat(user.getGroup()).isNull();
        verify(userRepository).save(user);
    }

    @Test
    void deleteGroupClearsMembersWhenRequestedByCreator() {
        Group group = new Group();
        group.setId(1L);
        User creator = new User();
        creator.setUsername("alice");
        group.setCreator(creator);

        User member = new User();
        member.setGroup(group);
        given(groupRepository.findById(1L)).willReturn(Optional.of(group));
        given(userRepository.findByGroupId(1L)).willReturn(List.of(member));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("alice", "password"));

        groupService.deleteGroup(1L);

        assertThat(member.getGroup()).isNull();
        verify(userRepository).saveAll(List.of(member));
        verify(groupRepository).delete(group);
    }

    @Test
    void deleteGroupRejectsNonCreator() {
        Group group = new Group();
        group.setId(1L);
        User creator = new User();
        creator.setUsername("alice");
        group.setCreator(creator);
        given(groupRepository.findById(1L)).willReturn(Optional.of(group));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("bob", "password"));

        assertThrows(AccessDeniedException.class, () -> groupService.deleteGroup(1L));

        verify(groupRepository, never()).delete(any(Group.class));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }
}
