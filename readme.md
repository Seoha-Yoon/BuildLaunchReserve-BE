# BuildLaunchReserve-BE 

## General Project Structure 
```
├── HELP.md
├── build.gradle
├── gradle
│   └── wrapper
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── gradlew
├── gradlew.bat
├── settings.gradle
└── src
├── main
│   ├── java
│   │   └── com
│   │       └── buildlaunchservice
│   │           └── BuildLaunchReserve
│   │               ├── BuildLaunchReserveApplication.java
│   │               ├── client                              # 외부 클라이언트
│   │               ├── config                              # Spring boot Configure Bean
│   │               ├── constant                            # Enum 기반의 constants
│   │               ├── controller                          # Rest Controller
│   │               ├── entity                              # JPA Entity
│   │               ├── exception                           # 예외처리 관련 
│   │               ├── model                               # Value Object Model (DAO, DTO etc..)
│   │               ├── repository                          # Repository 
│   │               ├── service                             # Service
│   │               └── util                                # 유틸리티
│   └── resources
│       ├── application-dev-confidential.yml                      # 개발 환경 credential - gitignore 처리됨 담당자로부터 전달받을 것
│       ├── application-prod-confidential.yml                     # 운영 환경 credential - gitignore 처리됨 담당자로부터 전달받을 것
│       ├── application.properties
│       ├── static
│       └── templates
└── test
└── java
└── com
└── buildlaunchservice
└── BuildLaunchReserve
└── BuildLaunchReserveApplicationTests.java
```
