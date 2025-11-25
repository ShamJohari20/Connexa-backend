package com.connexa.sj.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
public class Message {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@NonNull
	private Long senderId;
	
	@NonNull
	private Long receiverId;

	@NonNull
	@Column(columnDefinition = "TEXT")
	private String text;

	@NonNull
	private LocalDateTime timestamp;

}
