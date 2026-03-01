@echo off
setlocal enabledelayedexpansion

REM Build script for Windows.
REM Run it inside:
REM   - x64 Native Tools Command Prompt for VS 2022, OR
REM   - Visual Studio 2019 Developer Command Prompt
REM
REM If you only have a newer Visual Studio (unsupported by nvcc), you may try:
REM   set ALLOW_UNSUPPORTED=1
REM but the recommended fix is to install VS 2019/2022 Build Tools and use the proper prompt.

set ARCH=sm_89
if not "%~1"=="" set ARCH=%~1

set EXTRA_NVCC=
if "%ALLOW_UNSUPPORTED%"=="1" set EXTRA_NVCC=-allow-unsupported-compiler
set OUTDIR=bin
set EXE=%OUTDIR%\lab5p2_cuda.exe

if not exist %OUTDIR% mkdir %OUTDIR%

echo [lab5part2] Building %EXE% for -arch=%ARCH%

echo [lab5part2] Environment check:
echo   VisualStudioVersion=%VisualStudioVersion%
echo   VSCMD_VER=%VSCMD_VER%
where cl >nul 2>nul
if errorlevel 1 (
  echo [lab5part2] WARNING: cl.exe not found in PATH. You are probably NOT in a VS Developer Command Prompt.
) else (
  echo [lab5part2] cl.exe:
  where cl
  echo [lab5part2] cl version:
  cl 2>&1 | findstr /i "Version"
)

if not "%EXTRA_NVCC%"=="" (
  echo [lab5part2] NOTE: Using nvcc extra flag: %EXTRA_NVCC%
)

set SRCS=src\main_runner.cu src\gemm_cublas.cu src\inv_lu_cusolver.cu

nvcc -O2 -std=c++14 -Iinclude -arch=%ARCH% %EXTRA_NVCC% %SRCS% -o %EXE% -lcublas -lcusolver

if errorlevel 1 (
  echo [lab5part2] Build failed.
  echo [lab5part2] If you see "unsupported Microsoft Visual Studio version", fix by:
  echo   - Installing VS 2019/2022 Build Tools
  echo   - Opening the VS2019/VS2022 x64 Developer Command Prompt
  echo   - Re-running this script
  echo [lab5part2] Workaround (not recommended):
  echo   set ALLOW_UNSUPPORTED=1
  echo   scripts\build_win.cmd
  exit /b 1
)

echo [lab5part2] Build OK. Run:
echo   %EXE%
endlocal
