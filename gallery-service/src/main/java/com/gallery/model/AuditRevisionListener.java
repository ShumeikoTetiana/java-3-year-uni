package com.gallery.model;

import com.gallery.config.SecurityAuditorAware;
import org.hibernate.envers.RevisionListener;

public class AuditRevisionListener implements RevisionListener {
    @Override
    public void newRevision(Object revisionEntity) {
        ((AuditRevision) revisionEntity).setUsername(SecurityAuditorAware.currentUser());
    }
}
