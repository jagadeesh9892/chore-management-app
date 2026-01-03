import React, { FC } from 'react';
import { format } from 'date-fns';
import { CheckCircle, Trash2 } from 'lucide-react';
import '../styles/ChoreCard.css';
import { Chore } from '../types';

interface ChoreCardProps {
  chore: Chore;
  onComplete: (choreId: number) => void;
  onDelete: (choreId: number) => void;
  onEdit: (chore: Chore) => void;
}

const ChoreCard: FC<ChoreCardProps> = ({ chore, onComplete, onDelete, onEdit }) => {
  const priorityClass = `priority-${chore.priority.toLowerCase()}`;
  const statusClass = `status-${chore.status.toLowerCase()}`;

  return (
    <div className={`chore-card ${statusClass}`}>
      <div className="chore-header">
        <h4>{chore.title}</h4>
        <span className={`priority-badge ${priorityClass}`}>{chore.priority}</span>
      </div>

      {chore.description && <p className="chore-description">{chore.description}</p>}

      <div className="chore-details">
        <div className="detail-row">
          <span className="label">Due:</span>
          <span>{format(new Date(chore.dueDateTime), 'MMM dd, yyyy HH:mm')}</span>
        </div>
        {chore.assignee && (
          <div className="detail-row">
            <span className="label">Assigned to:</span>
            <span>{chore.assignee.firstName} {chore.assignee.lastName}</span>
          </div>
        )}
        <div className="detail-row">
          <span className="label">Status:</span>
          <span className="status-badge">{chore.status}</span>
        </div>
      </div>

      <div className="chore-actions">
        {chore.status !== 'COMPLETED' && (
          <button
            className="btn-complete"
            onClick={() => onComplete(chore.id)}
            title="Mark as complete"
          >
            <CheckCircle size={16} />
            Complete
          </button>
        )}
        <button className="btn-edit" onClick={() => onEdit(chore)}>
          Edit
        </button>
        <button
          className="btn-delete"
          onClick={() => onDelete(chore.id)}
          title="Delete chore"
        >
          <Trash2 size={16} />
        </button>
      </div>
    </div>
  );
};

export default ChoreCard;
