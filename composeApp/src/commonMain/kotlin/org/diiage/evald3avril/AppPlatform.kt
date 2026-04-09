package org.diiage.evald3avril

/**
 * Indique si l'application s'exécute sur Desktop (JVM).
 * Utilisé dans [App] pour choisir entre la disposition mobile (navigation)
 * et la disposition Desktop (master-detail).
 */
expect val isDesktop: Boolean
