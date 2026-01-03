import React, { useState, FC } from 'react';
import { choreAPI, userAPI } from '../services/api';
import { format } from 'date-fns';
import '../styles/ChoreForm.css';
import { Chore, UserDTO } from '../types';

interface ChoreFormProps {
  onChoreCreated: (chore: Chore) => void;
  onCancel: () => void;
  assignees?: UserDTO[];
}

interface FormData {
  title: string;
  description: string;
  dueDateTime: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH';
  assigneeId: number | string;
  createdById: number | string;
  recurrenceType: 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'CUSTOM' | null;
  recurrenceInterval: number | null;
  recurrenceDays: string;
  recurrenceEndDate: string | null;
}

const ChoreForm: FC<ChoreFormProps> = ({ onChoreCreated, onCancel, assignees = [] }) => {
  const [formData, setFormData] = useState<FormData>({
    title: '',
    description: '',
    dueDateTime: '',
    priority: 'MEDIUM',
    assigneeId: '',
    createdById: localStorage.getItem('userId') || '',
    recurrenceType: null,
    recurrenceInterval: null,
    recurrenceDays: '',
    recurrenceEndDate: null,
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: value === '' ? (name.includes('Interval') ? null : name.includes('End') ? null : '') : value,
    }));
  };

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setLoading(true);
    setError(null);

    try {
      const response = await choreAPI.createChore({
        title: formData.title,
        description: formData.description || undefined,
        dueDateTime: formData.dueDateTime,
        priority: formData.priority,
        assigneeId: Number(formData.assigneeId),
        createdById: Number(formData.createdById),
        recurrenceType: formData.recurrenceType,
        recurrenceInterval: formData.recurrenceInterval,
        recurrenceDays: formData.recurrenceDays,
        recurrenceEndDate: formData.recurrenceEndDate,
      });
      onChoreCreated(response.data);
      setFormData({
        title: '',
        description: '',
        dueDateTime: '',
        priority: 'MEDIUM',
        assigneeId: '',
        createdById: localStorage.getItem('userId') || '',
        recurrenceType: null,
        recurrenceInterval: null,
        recurrenceDays: '',
        recurrenceEndDate: null,
      });
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to create chore');
    } finally {
      setLoading(false);
    }
  };

  return (
    <form className="chore-form" onSubmit={handleSubmit}>
      <h3>Create New Chore</h3>
      
      {error && <div className="error-message">{error}</div>}

      <div className="form-group">
        <label htmlFor="title">Chore Title *</label>
        <input
          type="text"
          id="title"
          name="title"
          value={formData.title}
          onChange={handleChange}
          required
          placeholder="e.g., Clean kitchen"
        />
      </div>

      <div className="form-group">
        <label htmlFor="description">Description</label>
        <textarea
          id="description"
          name="description"
          value={formData.description}
          onChange={handleChange}
          placeholder="Add details about the chore"
        />
      </div>

      <div className="form-row">
        <div className="form-group">
          <label htmlFor="dueDateTime">Due Date & Time *</label>
          <input
            type="datetime-local"
            id="dueDateTime"
            name="dueDateTime"
            value={formData.dueDateTime}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label htmlFor="priority">Priority</label>
          <select name="priority" value={formData.priority} onChange={handleChange}>
            <option value="LOW">Low</option>
            <option value="MEDIUM">Medium</option>
            <option value="HIGH">High</option>
          </select>
        </div>
      </div>

      <div className="form-group">
        <label htmlFor="assigneeId">Assign To *</label>
        <select
          id="assigneeId"
          name="assigneeId"
          value={formData.assigneeId}
          onChange={handleChange}
          required
        >
          <option value="">Select a team member</option>
          {assignees.map((user) => (
            <option key={user.id} value={user.id}>
              {user.firstName} {user.lastName}
            </option>
          ))}
        </select>
      </div>

      <div className="form-group">
        <label htmlFor="recurrenceType">Recurrence</label>
        <select name="recurrenceType" value={formData.recurrenceType || ''} onChange={handleChange}>
          <option value="">None</option>
          <option value="DAILY">Daily</option>
          <option value="WEEKLY">Weekly</option>
          <option value="MONTHLY">Monthly</option>
          <option value="CUSTOM">Custom</option>
        </select>
      </div>

      {formData.recurrenceType && (
        <>
          <div className="form-group">
            <label htmlFor="recurrenceInterval">Repeat Every (days/weeks/months)</label>
            <input
              type="number"
              id="recurrenceInterval"
              name="recurrenceInterval"
              value={formData.recurrenceInterval || ''}
              onChange={handleChange}
              min="1"
            />
          </div>

          {formData.recurrenceType === 'WEEKLY' && (
            <div className="form-group">
              <label htmlFor="recurrenceDays">Days (comma-separated: MON,TUE,WED...)</label>
              <input
                type="text"
                id="recurrenceDays"
                name="recurrenceDays"
                value={formData.recurrenceDays}
                onChange={handleChange}
                placeholder="MON,WED,FRI"
              />
            </div>
          )}

          <div className="form-group">
            <label htmlFor="recurrenceEndDate">End Date (optional)</label>
            <input
              type="datetime-local"
              id="recurrenceEndDate"
              name="recurrenceEndDate"
              value={formData.recurrenceEndDate || ''}
              onChange={handleChange}
            />
          </div>
        </>
      )}

      <div className="form-actions">
        <button type="submit" disabled={loading}>
          {loading ? 'Creating...' : 'Create Chore'}
        </button>
        <button type="button" onClick={onCancel} className="cancel-btn">
          Cancel
        </button>
      </div>
    </form>
  );
};

export default ChoreForm;
