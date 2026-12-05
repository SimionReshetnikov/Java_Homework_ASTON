package org.aston.homework_four.controller;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.aston.homework_four.DTO.request.UserRequestDto;
import org.aston.homework_four.DTO.response.UserResponseDto;
import org.aston.homework_four.assembler.UserModelAssembler;
import org.aston.homework_four.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/users")
@Validated
public class UserController {
    private final UserService userService;
    private final UserModelAssembler userModelAssembler;

    @Autowired
    public UserController(UserService userService, UserModelAssembler userModelAssembler) {
        this.userService = userService;
        this.userModelAssembler = userModelAssembler;
    }

    @Tag(name = "POST", description = "POST-методы User API")
    @PostMapping
    public ResponseEntity<EntityModel<UserResponseDto>> createUser(@Valid @RequestBody UserRequestDto userRequestDTO) {
        UserResponseDto result = userService.saveUser(userRequestDTO);
        EntityModel<UserResponseDto> entityModel = userModelAssembler.toModel(result);

        return ResponseEntity.created(entityModel.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(entityModel);
    }

    @Tag(name = "PUT", description = "PUT-методы User API")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<UserResponseDto>> updateUser(@Parameter(description = "Id пользователя, данные которого нужно изменить",
                                                                  required = true)
                                                          @PathVariable long id,
                                                      @Valid @RequestBody UserRequestDto userUpdate) {
        return userService.updateUser(id, userUpdate)
                .map(userModelAssembler::toModel)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Tag(name = "GET", description = "GET-методы User API")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<UserResponseDto>> findById(@Parameter(description = "Id пользователя", required = true)
                                                        @PathVariable long id) {
        return userService.findById(id)
                .map(userModelAssembler::toModel)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Tag(name = "GET", description = "GET-методы User API")
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<UserResponseDto>>> findAll() {
        List<UserResponseDto> users = userService.findAll();
        return ResponseEntity.ok(userModelAssembler.toCollectionModel(users));
    }

    @Tag(name = "DELETE", description = "DELETE-методы User API")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@Parameter(description = "Id пользователя", required = true)
                                               @PathVariable long id) {
        if (userService.deleteUser(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
