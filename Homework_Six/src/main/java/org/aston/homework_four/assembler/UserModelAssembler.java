package org.aston.homework_four.assembler;

import org.aston.homework_four.DTO.response.UserResponseDto;
import org.aston.homework_four.controller.UserController;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class UserModelAssembler implements RepresentationModelAssembler<UserResponseDto, EntityModel<UserResponseDto>> {
    @Override
    public EntityModel<UserResponseDto> toModel(UserResponseDto dto) {
        return EntityModel.of(dto,
                linkTo(methodOn(UserController.class).findById(dto.getId())).withSelfRel(),
                linkTo(methodOn(UserController.class).findAll()).withRel("users"),
                linkTo(methodOn(UserController.class).updateUser(dto.getId(), null)).withRel("update"),
                linkTo(methodOn(UserController.class).deleteUser(dto.getId())).withRel("delete")
        );
    }

    @Override
    public CollectionModel<EntityModel<UserResponseDto>> toCollectionModel(Iterable<? extends UserResponseDto> entities) {
        CollectionModel<EntityModel<UserResponseDto>> collectionModel = RepresentationModelAssembler
                .super.toCollectionModel(entities);
        collectionModel.add(linkTo(methodOn(UserController.class).findAll()).withSelfRel());
        return collectionModel;
    }
}
