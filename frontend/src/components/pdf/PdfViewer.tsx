import { useState, useCallback } from 'react';
import { Document, Page, pdfjs } from 'react-pdf';
import { Highlighter, StickyNote, Download, ChevronLeft, ChevronRight, Trash2 } from 'lucide-react';
import { useAnnotations, useAddAnnotation, useDeleteAnnotation } from '../../hooks/useSongs';
import type { PdfAnnotation } from '../../types';
import 'react-pdf/dist/esm/Page/AnnotationLayer.css';
import 'react-pdf/dist/esm/Page/TextLayer.css';

pdfjs.GlobalWorkerOptions.workerSrc = `//unpkg.com/pdfjs-dist@${pdfjs.version}/build/pdf.worker.min.js`;

interface Props {
  pdfUrl: string;
  slug: string;
}

const COLORS = ['#fbbf24', '#34d399', '#60a5fa', '#f87171', '#a78bfa'];

export default function PdfViewer({ pdfUrl, slug }: Props) {
  const [numPages, setNumPages] = useState(0);
  const [pageNumber, setPageNumber] = useState(1);
  const [tool, setTool] = useState<'highlight' | 'note' | null>(null);
  const [selectedColor, setSelectedColor] = useState(COLORS[0]);
  const [noteText, setNoteText] = useState('');
  const [showNoteInput, setShowNoteInput] = useState(false);
  const [pendingPosition, setPendingPosition] = useState<{ x: number; y: number } | null>(null);

  const { data: annotations = [] } = useAnnotations(slug);
  const addAnnotation = useAddAnnotation(slug);
  const deleteAnnotation = useDeleteAnnotation(slug);

  const pageAnnotations = annotations.filter(a => a.pageNumber === pageNumber);

  const onDocumentLoadSuccess = ({ numPages }: { numPages: number }) => {
    setNumPages(numPages);
  };

  const handlePageClick = useCallback((e: React.MouseEvent<HTMLDivElement>) => {
    if (!tool) return;
    const rect = e.currentTarget.getBoundingClientRect();
    const x = ((e.clientX - rect.left) / rect.width) * 100;
    const y = ((e.clientY - rect.top) / rect.height) * 100;

    if (tool === 'highlight') {
      addAnnotation.mutate({
        pageNumber,
        x: x - 10,
        y: y - 1,
        width: 20,
        height: 2,
        type: 'highlight',
        color: selectedColor,
        content: null,
      });
    } else if (tool === 'note') {
      setPendingPosition({ x, y });
      setShowNoteInput(true);
    }
  }, [tool, pageNumber, selectedColor, addAnnotation]);

  const submitNote = () => {
    if (!pendingPosition || !noteText.trim()) return;
    addAnnotation.mutate({
      pageNumber,
      x: pendingPosition.x,
      y: pendingPosition.y,
      width: 0,
      height: 0,
      type: 'note',
      color: selectedColor,
      content: noteText.trim(),
    });
    setNoteText('');
    setShowNoteInput(false);
    setPendingPosition(null);
  };

  const handleExport = async () => {
    // Download the annotated PDF info as JSON for now
    const data = JSON.stringify(annotations, null, 2);
    const blob = new Blob([data], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `${slug}-annotations.json`;
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div className="space-y-4">
      {/* Toolbar */}
      <div className="flex flex-wrap items-center gap-2 p-3 bg-gray-100 dark:bg-dark-card rounded-lg">
        <button
          onClick={() => setTool(tool === 'highlight' ? null : 'highlight')}
          className={`flex items-center gap-1 px-3 py-1.5 rounded text-sm transition-colors ${
            tool === 'highlight' ? 'bg-accent text-white' : 'bg-white dark:bg-dark-border text-gray-700 dark:text-dark-text hover:bg-gray-200 dark:hover:bg-dark-border/80'
          }`}
        >
          <Highlighter className="w-4 h-4" /> Highlight
        </button>
        <button
          onClick={() => setTool(tool === 'note' ? null : 'note')}
          className={`flex items-center gap-1 px-3 py-1.5 rounded text-sm transition-colors ${
            tool === 'note' ? 'bg-accent text-white' : 'bg-white dark:bg-dark-border text-gray-700 dark:text-dark-text hover:bg-gray-200 dark:hover:bg-dark-border/80'
          }`}
        >
          <StickyNote className="w-4 h-4" /> Note
        </button>

        <div className="flex items-center gap-1 ml-2">
          {COLORS.map(color => (
            <button
              key={color}
              onClick={() => setSelectedColor(color)}
              className={`w-6 h-6 rounded-full border-2 transition-transform ${
                selectedColor === color ? 'border-accent scale-110' : 'border-transparent'
              }`}
              style={{ backgroundColor: color }}
            />
          ))}
        </div>

        <button
          onClick={handleExport}
          className="ml-auto flex items-center gap-1 px-3 py-1.5 rounded text-sm bg-accent text-white hover:bg-accent-hover transition-colors"
        >
          <Download className="w-4 h-4" /> Export
        </button>
      </div>

      {/* Note input modal */}
      {showNoteInput && (
        <div className="flex items-center gap-2 p-3 bg-yellow-50 dark:bg-yellow-900/20 rounded-lg">
          <input
            type="text"
            value={noteText}
            onChange={e => setNoteText(e.target.value)}
            placeholder="Enter note text..."
            className="flex-1 px-3 py-1.5 rounded border border-gray-300 dark:border-dark-border bg-white dark:bg-dark-bg text-sm"
            onKeyDown={e => e.key === 'Enter' && submitNote()}
            autoFocus
          />
          <button onClick={submitNote} className="px-3 py-1.5 bg-accent text-white rounded text-sm">Add</button>
          <button onClick={() => { setShowNoteInput(false); setPendingPosition(null); }} className="px-3 py-1.5 bg-gray-300 dark:bg-dark-border rounded text-sm">Cancel</button>
        </div>
      )}

      {/* PDF Document */}
      <div className="relative border border-gray-200 dark:border-dark-border rounded-lg overflow-hidden" onClick={handlePageClick}>
        <Document file={pdfUrl} onLoadSuccess={onDocumentLoadSuccess} loading={<div className="flex items-center justify-center py-20 text-gray-500">Loading PDF...</div>}>
          <Page pageNumber={pageNumber} width={Math.min(800, typeof window !== 'undefined' ? window.innerWidth - 64 : 800)} />
        </Document>

        {/* Annotation overlays */}
        {pageAnnotations.map(ann => (
          <div
            key={ann.id}
            className="absolute group"
            style={{ left: `${ann.x}%`, top: `${ann.y}%`, width: ann.type === 'highlight' ? `${ann.width}%` : 'auto', height: ann.type === 'highlight' ? `${ann.height}%` : 'auto' }}
          >
            {ann.type === 'highlight' && (
              <div className="w-full h-full opacity-40" style={{ backgroundColor: ann.color }} />
            )}
            {ann.type === 'note' && (
              <div className="bg-yellow-200 dark:bg-yellow-700 text-xs p-1 rounded shadow max-w-[150px] truncate" title={ann.content || ''}>
                {ann.content}
              </div>
            )}
            <button
              onClick={(e) => { e.stopPropagation(); deleteAnnotation.mutate(ann.id); }}
              className="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-0.5 opacity-0 group-hover:opacity-100 transition-opacity"
            >
              <Trash2 className="w-3 h-3" />
            </button>
          </div>
        ))}
      </div>

      {/* Page navigation */}
      {numPages > 1 && (
        <div className="flex items-center justify-center gap-4">
          <button
            onClick={() => setPageNumber(p => Math.max(1, p - 1))}
            disabled={pageNumber <= 1}
            className="p-2 rounded-lg hover:bg-gray-100 dark:hover:bg-dark-border disabled:opacity-50 transition-colors"
          >
            <ChevronLeft className="w-5 h-5" />
          </button>
          <span className="text-sm text-gray-600 dark:text-dark-muted">
            Page {pageNumber} of {numPages}
          </span>
          <button
            onClick={() => setPageNumber(p => Math.min(numPages, p + 1))}
            disabled={pageNumber >= numPages}
            className="p-2 rounded-lg hover:bg-gray-100 dark:hover:bg-dark-border disabled:opacity-50 transition-colors"
          >
            <ChevronRight className="w-5 h-5" />
          </button>
        </div>
      )}

      {/* Annotations list */}
      {pageAnnotations.length > 0 && (
        <div className="space-y-2">
          <h4 className="text-sm font-medium text-gray-700 dark:text-dark-text">Annotations on this page</h4>
          {pageAnnotations.map(ann => (
            <div key={ann.id} className="flex items-center justify-between p-2 bg-gray-50 dark:bg-dark-card rounded text-sm">
              <div className="flex items-center gap-2">
                <div className="w-3 h-3 rounded-full" style={{ backgroundColor: ann.color }} />
                <span className="text-gray-600 dark:text-dark-muted capitalize">{ann.type}</span>
                {ann.content && <span className="text-gray-800 dark:text-dark-text truncate max-w-[200px]">{ann.content}</span>}
              </div>
              <button
                onClick={() => deleteAnnotation.mutate(ann.id)}
                className="text-red-500 hover:text-red-700 transition-colors"
              >
                <Trash2 className="w-4 h-4" />
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
