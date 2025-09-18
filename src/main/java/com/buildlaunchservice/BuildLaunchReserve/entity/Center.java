package com.buildlaunchservice.BuildLaunchReserve.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Entity
@Table(name = "center")
@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Center extends BaseAuditingEntity {

	@Id
	@Column(name = "center_id")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "name")
	@Enumerated(EnumType.STRING)
	private CenterName name;

	@Column(name = "status")
	@Enumerated(EnumType.STRING)
	private Status status;

	@Builder.Default
	@OneToMany(mappedBy = "center")
	private List<Member> memberList = new ArrayList<>();

	@Builder.Default
	@OneToMany(mappedBy = "center")
	private List<Team> teamList = new ArrayList<>();

	public enum Status {
		INACTIVE, ACTIVE
	}

	public enum CenterName {
		BUILD("Build Center", "build"), LAUNCH("AWS Launch", "launch");

		private final String workspace;
		private final String code;

		CenterName(String workspace, String code) {
			this.workspace = workspace; this.code = code;
		}

		public String label() {
			return workspace;
		}

		public String code() {
			return code;
		}

		public static CenterName valueOfWorkspace(String label) {
            return Arrays.stream(values())
				.filter(value -> value.workspace.equals(label))
				.findAny()
				.orElse(null);
		}

		public static CenterName valueOfCode(String code) {
			return Arrays.stream(values())
				.filter(value -> value.code.equals(code))
				.findAny()
				.orElse(null);
		}
	}

}
