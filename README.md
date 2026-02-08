# TSConfigurator (TSC)

TSConfigurator is a Java desktop application used to configure STM32 devices and flash firmware using DFU.

## Features
- Login system using Spring Boot backend
- USB device detection
- COM port scanning
- Firmware flashing (.bin and .dfu)
- Download and flash firmware from URL
- Terminal logging

## Requirements
- JDK 21
- Windows OS
- DFU-Util
- STM32 in DFU mode
- Spring Boot backend running

## How to Run
1. Install JDK 21
2. Run Spring Boot backend
3. Run TSConfigurator Java application
4. Login using:
   - Username: bambang
   - Password: mawar
5. Connect STM32 device
6. Scan USB and flash firmware

## Tools Used
- Java Swing
- Spring Boot
- DFU-Util
- STM32

## Notes
Make sure DFU-Util path is configured correctly in the source code.
