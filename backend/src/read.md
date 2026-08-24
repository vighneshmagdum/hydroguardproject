                         FARMER
                           │
                           ▼
                    React Native App
                           │
                        REST/JWT
                           │
                           ▼
                  ┌─────────────────┐
                  │  SPRING BOOT    │
                  │                 │
                  │ Controllers     │
                  │ Services        │
                  │ Security        │
                  │ Repositories    │
                  │ MQTT            │
                  └───────┬─────────┘
                          │
              ┌───────────┼─────────────┐
              │           │             │
              ▼           ▼             ▼
         PostgreSQL    FastAPI       MQTT Broker
                          │              │
                          │              │
                    ┌─────┴─────┐        │
                    │           │        │
                    ▼           ▼        ▼
                  AI Plan   AI Chat   ESP8266
                                      │
                         ┌────────────┼────────────┐
                         │            │            │
                      Sensors      Pump Relay   Valve Relay
                         │            │            │
                         ▼            └─────┬──────┘
                    Telemetry                │
                                             ▼
                                         Irrigation
                                             │
                                      Water Flow Sensor
                                             │
                                             ▼
                                         Telemetry