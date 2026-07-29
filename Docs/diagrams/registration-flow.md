                  Registration Flow

                POST /register
                      │
                      ▼
             RegistrationController
                      │
                      ▼
             RegistrationService
                      │
          ┌───────────┴────────────┐
          ▼                        ▼
     Email VO               Password Validation
          │                        │
          └───────────┬────────────┘
                      ▼
            PasswordEncoder
                      │
                      ▼
                 User Aggregate
                      │
                      ▼
              UserRepository Port
                      │
                      ▼
            Repository Adapter
                      │
                      ▼
                UserEntity
                      │
                      ▼
               PostgreSQL