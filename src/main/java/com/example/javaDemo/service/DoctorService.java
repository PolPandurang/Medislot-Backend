
package com.example.javaDemo.service;

import com.example.javaDemo.dto.DoctorRegisterRequest;
import com.example.javaDemo.entity.Doctor;
import com.example.javaDemo.entity.Role;
import com.example.javaDemo.entity.User;

import com.example.javaDemo.exception.BadRequestException;
import com.example.javaDemo.exception.ConflictException;
import com.example.javaDemo.exception.ExternalServiceException;
import com.example.javaDemo.exception.ResourceNotFoundException;

import com.example.javaDemo.repository.DoctorRepository;
import com.example.javaDemo.repository.UserRepository;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class DoctorService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private Cloudinary cloudinary;

    @Transactional
    public Doctor registerDoctor(
            DoctorRegisterRequest request,
            MultipartFile image) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already exists");
        }

        // Create User
        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());

        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole(Role.DOCTOR);

        User savedUser = userRepository.save(user);

        // Create Doctor
        Doctor doctor = new Doctor();

        doctor.setUser(savedUser);
        doctor.setName(request.getName());
        doctor.setSpeciality(request.getSpeciality());
        doctor.setDegree(request.getDegree());
        doctor.setExperience(request.getExperience());
        doctor.setFees(request.getFees());
        doctor.setAddress(request.getAddress());
        doctor.setAbout(request.getAbout());

        // Upload image to Cloudinary
        if (image != null && !image.isEmpty()) {

            if (image.getSize() > 5 * 1024 * 1024) {
                throw new BadRequestException(
                        "Image size must be less than 5MB"
                );
            }

            String contentType = image.getContentType();

            if (contentType == null ||
                    !Arrays.asList(
                            "image/jpeg",
                            "image/png",
                            "image/webp"
                    ).contains(contentType)) {

                throw new BadRequestException(
                        "Only JPG, PNG and WEBP images are allowed"
                );
            }

            try {

                Map<?, ?> uploadResult = cloudinary.uploader().upload(
                        image.getBytes(),
                        ObjectUtils.asMap(
                                "folder", "medislot/doctors",
                                "resource_type", "image"
                        )
                );

                String imageUrl =
                        uploadResult.get("secure_url").toString();

                doctor.setImage(imageUrl);

            } catch (Exception e) {

                throw new ExternalServiceException(
                        "Doctor image upload failed",
                        e
                );
            }
        }

        return doctorRepository.save(doctor);
    }

    // Get all doctors
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    // Get doctor by ID
    public Doctor getDoctorById(Long id) {

        return doctorRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Doctor not found with ID: " + id
                        )
                );
    }
}
