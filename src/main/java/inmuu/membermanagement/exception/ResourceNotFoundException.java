package inmuu.membermanagement.exception;

import inmuu.membermanagement.enums.CourseEnum;

public class ResourceNotFoundException extends RuntimeException{

    public ResourceNotFoundException(String resourceName, Long resourceId) {
        super(String.format("%s not found with id '%d'", resourceName, resourceId));
    }

    public ResourceNotFoundException(String course, CourseEnum courseName) {

        super(String.format("%s not found with id '%d'", course, courseName));
    }
}
