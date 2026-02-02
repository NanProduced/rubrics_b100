# Use Eclipse Temurin OpenJDK as base image
FROM eclipse-temurin:17-jdk

# Install build essentials and utilities
RUN apt-get update && apt-get install -y \
    make \
    vim \
    nano \
    curl \
    git \
    && rm -rf /var/lib/apt/lists/*

# Set working directory
WORKDIR /workspace

# Copy project files
COPY . .

# Default to bash shell for development
CMD ["/bin/bash"]