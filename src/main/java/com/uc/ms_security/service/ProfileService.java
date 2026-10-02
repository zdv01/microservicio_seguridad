package com.uc.ms_security.service;

import com.uc.ms_security.dto.profile.CreateProfileDTO;
import com.uc.ms_security.dto.profile.ProfileResponseDTO;
import com.uc.ms_security.dto.profile.UpdateProfileDTO;
import com.uc.ms_security.entity.Profile;
import com.uc.ms_security.entity.User;
import com.uc.ms_security.exception.ApplicationException;
import com.uc.ms_security.exception.ErrorCase;
import com.uc.ms_security.mapper.ProfileMapper;
import com.uc.ms_security.repository.ProfileRepository;
import com.uc.ms_security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final ProfileMapper profileMapper;

    public ProfileResponseDTO create(CreateProfileDTO dto) {
        if (profileRepository.existsByUser_Id(dto.getUserId())) {
            throw new ApplicationException(
                    ErrorCase.ALREADY_EXISTS,
                    "El usuario ya tiene un perfil"
            );
        }

        User user = findUser(dto.getUserId());
        Profile profile = profileMapper.toEntity(dto, user);
        user.setProfile(profile);
        return profileMapper.toResponseDTO(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<ProfileResponseDTO> findAll() {
        return profileMapper.toResponseDTOList(profileRepository.findAll());
    }

    @Transactional(readOnly = true)
    public ProfileResponseDTO findById(Long id) {
        return profileMapper.toResponseDTO(findProfile(id));
    }

    public ProfileResponseDTO update(Long id, UpdateProfileDTO dto) {
        Profile profile = findProfile(id);
        if (profileRepository.existsByUser_IdAndIdNot(dto.getUserId(), id)) {
            throw new ApplicationException(
                    ErrorCase.ALREADY_EXISTS,
                    "El usuario ya tiene otro perfil"
            );
        }

        User oldUser = profile.getUser();
        User newUser = findUser(dto.getUserId());
        if (!oldUser.getId().equals(newUser.getId())) {
            oldUser.setProfile(null);
        }

        profileMapper.updateEntity(dto, profile, newUser);
        newUser.setProfile(profile);
        return profileMapper.toResponseDTO(profileRepository.save(profile));
    }

    public void delete(Long id) {
        Profile profile = findProfile(id);
        profile.getUser().setProfile(null);
        profileRepository.delete(profile);
    }

    private Profile findProfile(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCase.NOT_FOUND,
                        "Perfil no encontrado con id: " + id
                ));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCase.NOT_FOUND,
                        "Usuario no encontrado con id: " + id
                ));
    }
}
