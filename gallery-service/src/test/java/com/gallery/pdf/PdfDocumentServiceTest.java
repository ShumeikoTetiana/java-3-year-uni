package com.gallery.pdf;

import com.gallery.exception.ReportTooLargeException;
import com.gallery.repository.PhotoRepository;
import com.gallery.service.AlbumService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

class PdfDocumentServiceTest {
    private final PdfRenderer renderer = mock(PdfRenderer.class);
    private final PhotoRepository photos = mock(PhotoRepository.class);

    @Test
    void reportOverLimitIsRejected() {
        PdfDocumentService service = new PdfDocumentService(renderer, mock(AlbumService.class), photos,
                "Europe/Kyiv", 10);
        when(photos.count()).thenReturn(11L);

        assertThrows(ReportTooLargeException.class, service::photosReport);
        verify(renderer, never()).render(any(), any());
    }
}
